# pos-whatsapp-webhook (Cloudflare + WhatsApp Cloud API Webhook)

This is a **complete runnable Spring Boot project** to receive **WhatsApp Cloud API webhooks** behind **Cloudflare**.

## What you get
- `GET /webhooks/whatsapp` verification handshake (`hub.challenge`)
- `POST /webhooks/whatsapp` webhook receiver
  - Validates `X-Hub-Signature-256` with your **Meta App Secret**
  - Best-effort **idempotency** (in-memory; replace with Redis/DB)
  - Minimal "POS" conversation demo (draft order flow)
- Optional: send reply messages back via Graph API (requires token + phone_number_id)

---

## 1) Run locally

### Requirements
- Java 17+
- Maven 3.9+

### Configure env vars
Copy `.env.example` to `.env` and export variables, or set them in your shell.

```bash
export WA_VERIFY_TOKEN="your_verify_token"
export META_APP_SECRET="your_meta_app_secret"
# Optional (for sending replies):
export WA_ACCESS_TOKEN="your_graph_api_access_token"
export WA_PHONE_NUMBER_ID="your_phone_number_id"
```

### Start
```bash
mvn spring-boot:run
```

Test:
- `GET http://localhost:8080/actuator` (not enabled by default)
- `GET http://localhost:8080/webhooks/whatsapp?...` (Meta verification uses public URL)

---

## 2) Expose the webhook with Cloudflare Tunnel (recommended)

### Install `cloudflared`
Follow Cloudflare docs for your OS.

### Create a tunnel
```bash
cloudflared tunnel login
cloudflared tunnel create pos-whatsapp
```

### Create `cloudflared/config.yml`
See `cloudflared/config.yml` in this repo.

Example:
- Host: `api.yourdomain.com`
- Service: `http://localhost:8080`

### Run tunnel
```bash
cloudflared tunnel run pos-whatsapp
```

Now your webhook URL is:
`https://api.yourdomain.com/webhooks/whatsapp`

---

## 3) Configure Meta Webhooks (WhatsApp)

In Meta Developer Dashboard:
1. Configure Webhook Callback URL:
   - `https://api.yourdomain.com/webhooks/whatsapp`
2. Verify token:
   - same as `WA_VERIFY_TOKEN`
3. Subscribe to WhatsApp **messages** field.

Meta will call your GET endpoint; if accepted you return `hub.challenge`.

---

## 4) Production notes (important)
- Put heavy processing on async queue; **respond 200 OK fast**
- Replace in-memory idempotency with Redis/DB
- Store inbound events for audit
- Consider rate limiting / WAF rules on Cloudflare
- Never disable signature verification in production

---

## Endpoints
- `GET /webhooks/whatsapp`
- `POST /webhooks/whatsapp`

---

## Project structure
- `WhatsAppWebhookController` – verify + receive webhook
- `SignatureUtils` – validates `X-Hub-Signature-256`
- `WhatsAppMessageService` – handles webhook and responds
- `SimplePosOrderService` – minimal POS flow demo
- `WhatsAppClient` – sends messages via Graph API (optional)