import uuid
from datetime import UTC

from fastapi import APIRouter, Depends, HTTPException
from app.services.openrouter import ask_openrouter

from app.deps import NowDep, ProviderDep, SessionDep, SettingsDep, get_current_user
from app.routers.data import build_budgets, local_today
from app.schemas import AssistantMessageOut, ChatIn, ChatOut
from app.services.assistant import generate_reply

router = APIRouter(prefix="/api/assistant", tags=["assistant"], dependencies=[Depends(get_current_user)])


@router.post("/chat", response_model=ChatOut)
def chat(body: ChatIn, provider: ProviderDep, session: SessionDep, settings: SettingsDep, now: NowDep) -> ChatOut:
    electricity = provider.electrical_reading(now)
    water = provider.water_reading(now)
    budgets = build_budgets(provider, session, now, local_today(settings, now))

    if settings.openrouter_api_key:
        source = "simulados" if settings.data_mode == "demo" else "de sensores"
        context = (
            f"Datos {source}.\n"
            f"Potencia actual: {electricity['power']:.1f} W.\n"
            f"Electricidad consumida hoy: {electricity['energy_today_kwh']:.3f} kWh.\n"
            f"Caudal actual: {water['flow_liters_per_minute']:.2f} L/min.\n"
            f"Agua consumida hoy: {water['liters_today']:.1f} L."
        )
        for budget in budgets:
            unit = "kWh" if budget.resource_type == "electricity" else "L"
            context += (
                f"\nPresupuesto de {budget.resource_type}: "
                f"{budget.current_usage:.2f} {unit} usados de "
                f"{budget.limit:.2f} {unit}; proyección mensual "
                f"{budget.estimated_final_usage:.2f} {unit}."
            )

        try:
            reply = ask_openrouter(
                api_key=settings.openrouter_api_key.get_secret_value(),
                model=settings.openrouter_model,
                question=body.message,
                history=body.history,
                context=context,
            )
        except (OSError, ValueError, KeyError, IndexError, TypeError) as error:
            raise HTTPException(
                status_code=502,
                detail="El asistente no pudo obtener una respuesta de OpenRouter.",
            ) from error
    else:
        reply = generate_reply(
            message=body.message,
            history=body.history,
            electricity=electricity,
            water=water,
            budgets=budgets,
        )

    return ChatOut(
        reply=AssistantMessageOut(id=str(uuid.uuid4()), role="assistant", text=reply, timestamp=now.astimezone(UTC))
    )
