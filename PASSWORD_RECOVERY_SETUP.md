# Password Recovery & SMTP Setup Guide (EBDP Smart Repair)

## 1. Required Environment Variables
Set these in Render (or your local terminal) — never commit credentials to GitHub:
- `MAIL_HOST` (e.g., `smtp.gmail.com`)
- `MAIL_PORT` (`587` for STARTTLS)
- `MAIL_USERNAME` (SMTP username / email)
- `MAIL_PASSWORD` (SMTP App Password)
- `MAIL_FROM` (e.g., `noreply@ebdp.et`)
- `APP_FRONTEND_URL` (e.g., `https://your-frontend.vercel.app` — used to build the reset link `/pages/reset-password.html?token=...`)

## 2. Local Development Behavior
- When `MAIL_HOST` is empty, `EmailService` safely logs a `[DEV EMAIL PREVIEW]` entry in the console instead of failing, so local testing works without SMTP credentials.
- Tokens are 32-byte `SecureRandom` values; only their **SHA-256 hash** is stored in `password_reset_tokens`.
- Default expiration: `30` minutes (`app.security.reset-token-minutes=30`).

## 3. Troubleshooting SMTP Errors
- **Authentication failed (535)**: Use a Gmail **App Password** (not your regular Gmail password) when 2-Step Verification is enabled.
- **Connection timeout**: Verify port `587` and `spring.mail.properties.mail.smtp.starttls.enable=true`.
- **Wrong reset link domain**: Confirm `APP_FRONTEND_URL` has no trailing typo and points to your Vercel URL.
