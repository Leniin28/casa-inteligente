import json
from urllib.request import Request, urlopen

from app.schemas import ChatMessageIn


def ask_openrouter(
    api_key: str,
    model: str,
    question: str,
    history: list[ChatMessageIn],
    context: str,
) -> str:
    messages = [
        {
            "role": "system",
            "content": (
                "Eres el asistente de Casa Inteligente. Responde en español "
                "y en pocas frases. Usa las lecturas proporcionadas para "
                "responder sobre la casa. Si falta un dato, dilo. "
                "Conserva las unidades y menciona si los datos son simulados.\n\n"
                f"Lecturas para esta consulta:\n{context}"
            ),
        }
    ]

    for previous in history[-4:]:
        messages.append({"role": previous.role, "content": previous.text})

    messages.append({"role": "user", "content": question})
    payload = {"model": model, "messages": messages, "max_completion_tokens": 300}

    request = Request(
        "https://openrouter.ai/api/v1/chat/completions",
        data=json.dumps(payload).encode("utf-8"),
        headers={
            "Authorization": f"Bearer {api_key}",
            "Content-Type": "application/json",
        },
        method="POST",
    )

    with urlopen(request, timeout=20) as response:
        result = json.load(response)

    text = result["choices"][0]["message"]["content"]
    if not isinstance(text, str) or not text.strip():
        raise ValueError("OpenRouter devolvió una respuesta vacía.")
    return text.strip()