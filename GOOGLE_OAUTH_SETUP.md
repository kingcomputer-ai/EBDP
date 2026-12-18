# Google OAuth 2.0 Setup Guide (EBDP Smart Repair)

This guide uses the exact Spring Security OAuth2 Client callback path configured in EBDP:
`/login/oauth2/code/google`

## Step-by-Step Google Cloud Console Setup

1. Open [Google Cloud Console](https://console.cloud.google.com/).
2. Create a new project (e.g., `EBDP-Smart-Repair`).
3. Go to **APIs & Services -> OAuth consent screen**:
   - Choose **External**.
   - App name: `EBDP Smart Repair`
   - User support email & Developer contact email: your email address.
   - Add scopes: `openid`, `profile`, `email`.
   - Under **Test users**, add your test Gmail accounts while the app is in Testing mode.
4. Go to **APIs & Services -> Credentials -> Create Credentials -> OAuth client ID**.
5. Select **Application type: Web application**.
6. Configure **Authorized JavaScript origins**:
   - Local development: `http://localhost:8080`
   - Production (Vercel): `https://your-frontend.vercel.app`
   - Production (Render): `https://your-backend.onrender.com`
7. Configure **Authorized redirect URIs** (exact Spring Security callback path):
   - Local development: `http://localhost:8080/login/oauth2/code/google`
   - Production (Render): `https://your-backend.onrender.com/login/oauth2/code/google`
8. Click **Create** and copy the **Client ID** and **Client Secret**.
9. Add them to **Render -> Environment**:
   - `GOOGLE_CLIENT_ID=<your-client-id>`
   - `GOOGLE_CLIENT_SECRET=<your-client-secret>`
   - `APP_FRONTEND_URL=https://your-frontend.vercel.app`
10. Test by clicking **Continue with Google** on `/pages/login.html` or `/login`.
