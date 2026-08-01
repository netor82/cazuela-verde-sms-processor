Este repo es una app Android, para Android 13 (SDK 33).

Toma el mensaje que viene de la transferencia SINPE y busca con expresiones regulares tres cosas:
- número de referencia
- monto
- descripción con formato ORDEN-XXXX

Una vez parsed, envía la info a un endpoint configurable.

Configuraciones:
- URL del API endpoint
- Número de teléfono origen (para que no lea de cualquier remitente sino del que se espere llegue el SINPE)
- API Key, va en el Bearer header
- Nombres de los parámetros, por si cambia el endpoint

El logo es propiedad de Cazuela Verde (cazuelaverde.com)
