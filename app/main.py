from fastapi import FastAPI, Request, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.openapi.utils import get_openapi
from fastapi.openapi.docs import get_swagger_ui_html
from fastapi.exceptions import RequestValidationError
from starlette.status import HTTP_422_UNPROCESSABLE_ENTITY
from starlette.responses import JSONResponse

from app.auth.router import router as auth_router
from app.auth.middleware import AuthMiddleware

app = FastAPI(title="Weather Outfit Recommender", version="0.1.0")

# ---------- Envelope helpers (inline; or import from a module) ----------
def api_ok(value=None, status_code: int = 200) -> JSONResponse:
    return JSONResponse(
        {
            "value": value,
            "isSuccess": True,
            "errors": [],
            "validationErrors": None,
            "pagedInfo": None,
        },
        status_code=status_code,
    )

def api_error(errors, status_code: int, validation_errors=None) -> JSONResponse:
    return JSONResponse(
        {
            "value": None,
            "isSuccess": False,
            "errors": errors,
            "validationErrors": validation_errors,
            "pagedInfo": None,
        },
        status_code=status_code,
    )

# ---------- Global error mappers -> your envelope ----------
@app.exception_handler(RequestValidationError)
async def validation_exception_handler(request: Request, exc: RequestValidationError):
    verrors = []
    for e in exc.errors():
        loc = e.get("loc", [])
        # pick last meaningful part ("email" from ["body","email"])
        field = next((p for p in reversed(loc) if p not in ("body", "query", "path", "header")),
                     (loc[-1] if loc else ""))
        verrors.append({"field": str(field), "message": e.get("msg", "Invalid input")})
    return api_error(errors=["Validation error"], status_code=HTTP_422_UNPROCESSABLE_ENTITY, validation_errors=verrors)

@app.exception_handler(HTTPException)
async def http_exception_handler(request: Request, exc: HTTPException):
    d = exc.detail
    if isinstance(d, str):
        return api_error(errors=[d], status_code=exc.status_code)
    if isinstance(d, list):
        # e.g. FastAPI-style [{"loc":[...],"msg":"..."}]
        verrors = []
        for item in d:
            msg = item.get("msg", "Invalid input")
            loc = item.get("loc", [])
            field = next((p for p in reversed(loc) if p not in ("body", "query", "path", "header")),
                         (loc[-1] if loc else ""))
            verrors.append({"field": str(field), "message": msg})
        return api_error(errors=["Validation error"], status_code=exc.status_code, validation_errors=verrors)
    if isinstance(d, dict):
        msg = d.get("message") or d.get("detail") or "Error"
        return api_error(errors=[msg], status_code=exc.status_code)
    return api_error(errors=["Error"], status_code=exc.status_code)

# ---------- Routers & middleware ----------
app.include_router(auth_router)
app.add_middleware(AuthMiddleware)

app.add_middleware(
    CORSMiddleware,
    allow_origins=[
        "http://localhost:3000",
        "http://127.0.0.1:3000",
        "http://localhost:4200",
        "http://10.0.2.2:8000"
    ],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ---------- Health / me ----------
@app.get("/healthz")
async def healthz():
    return {"status": "ok"}

@app.get("/me")
async def me(req: Request):
    return {"user_id": getattr(req.state, "user_id", None)}

# ---------- Swagger ----------
@app.get("/docs", include_in_schema=False)
async def custom_swagger_ui_html():
    return get_swagger_ui_html(
        openapi_url=app.openapi_url,
        title=f"{app.title} - Swagger UI",
        swagger_favicon_url="https://fastapi.tiangolo.com/img/favicon.png",
        swagger_js_url="https://cdn.jsdelivr.net/npm/swagger-ui-dist/swagger-ui-bundle.js",
        swagger_css_url="https://cdn.jsdelivr.net/npm/swagger-ui-dist/swagger-ui.css",
        swagger_ui_parameters={"withCredentials": True},
    )

def custom_openapi():
    if app.openapi_schema:
        return app.openapi_schema
    openapi_schema = get_openapi(
        title=app.title,
        version=app.version,
        description="Weather-Based Outfit Recommender API with JWT Authentication",
        routes=app.routes,
    )
    openapi_schema["components"]["securitySchemes"] = {
        "BearerAuth": {"type": "http", "scheme": "bearer", "bearerFormat": "JWT"}
    }
    for path in openapi_schema["paths"].values():
        for method in path.values():
            if not method.get("operationId", "").startswith(("login", "register", "activate", "healthz")):
                method["security"] = [{"BearerAuth": []}]
    app.openapi_schema = openapi_schema
    return app.openapi_schema

app.openapi = custom_openapi
