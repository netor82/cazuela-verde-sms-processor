# SMS SINPE Processor

Android app that listens for incoming SMS messages and, when a message arrives from a configurable source number, extracts payment data from it and reports it to a remote HTTP endpoint.

## Requirements

### SMS reception
- App listens for incoming SMS via a broadcast receiver.
- Source phone number is user-configurable (stored in app settings).
- Only messages from the configured source number are processed; all others are ignored.

### Processing pipeline
1. Take the SMS body text.
2. Convert it to uppercase.
3. Extract three pieces of information via pattern matching:
   - **amount**: a money value formatted as `nnn,nnn.00` (comma as thousands separator, dot as decimal separator).
   - **id**: pattern `ORDEN-XXXX` where `XXXX` is hexadecimal digits. This field is optional — the message may not contain it.
   - **reference**: a run of decimal digits, minimum length 8. Only the **last 5 digits** of the matched number are kept.

### Extraction fallback rules
- If **id** (`ORDEN-XXXX`) is not found: send it as an empty string (`{1}` = `""`).
- If **amount** is not found: default to `0`.
- If **reference** is not found: default to `10000`.

### Endpoint call
- POST request to a configurable HTTPS endpoint URL.
- Auth header: `Authorization: Bearer <SECRET>` — the secret is configurable in settings.
- Body is a configurable JSON template where placeholders `{1}` (id), `{2}` (amount), `{3}` (reference) are substituted into user-defined field names, e.g.:
  ```json
  {"amount": "{2}", "description": "{1}", "reference_number": "{3}"}
  ```
- For local testing, the HTTP client must accept self-signed certificates (trust-all, toggle in settings).
- Single attempt only — no retry. On failure (network error or non-2xx), log locally; do not retry.

### Settings screen
- Source phone number.
- Endpoint URL.
- Bearer token secret.
- JSON body template (with `{1}`/`{2}`/`{3}` placeholders).
- Toggle: allow self-signed HTTPS certs (testing).

### History screen
- Shows recently processed SMS messages: extracted id/amount/reference and the call result (success/failure).

### Target platform
- Target device: Android 13.

### Distribution
- Not published to the Play Store.
- Installed by sideloading the APK directly via USB (`adb install`).
- Since not distributed via Play Store, the Play-imposed restriction on `RECEIVE_SMS` (default-SMS-handler requirement) does not apply — a normal broadcast receiver with the `RECEIVE_SMS` runtime permission is sufficient.
