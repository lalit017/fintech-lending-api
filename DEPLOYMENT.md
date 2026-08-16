# Deploying Lending Desk live (Render)

This gets both the **backend** (`fintech-lending-api`) and the **frontend**
(`fintech-lending-frontend`) live on the internet, for free, using
[Render](https://render.com). Total time: ~15 minutes.

Why Render: it deploys straight from your existing `Dockerfile`, includes a free managed
PostgreSQL database, and needs no billing setup or server administration — unlike AWS,
which is worth doing later as a separate exercise once you want that specific resume
line, but is overkill just to get a working demo link today.

---

## 0. Push both projects to GitHub first

Render deploys from a GitHub repo. If you haven't already:

```bash
cd fintech-lending-api
git init && git add . && git commit -m "Initial commit"
# create a repo on github.com, then:
git remote add origin https://github.com/<you>/fintech-lending-api.git
git push -u origin main
```

Repeat the same for `fintech-lending-frontend` as its own repo (keeping backend and
frontend as separate repos is normal and keeps deploys independent).

---

## 1. Create the database

1. Go to [dashboard.render.com](https://dashboard.render.com) → **New** → **PostgreSQL**.
2. Name it `fintech-lending-db`, choose the **Free** plan, click **Create Database**.
3. Once it's provisioned, open it and copy the **Internal Database URL** — you'll use
   this in step 2. It looks like:
   ```
   postgres://user:password@dpg-xxxxx-a/fintech_lending
   ```

---

## 2. Deploy the backend

1. **New** → **Web Service** → connect your `fintech-lending-api` GitHub repo.
2. Render will detect the `Dockerfile` automatically — leave runtime as **Docker**.
3. Set these **environment variables** (Render dashboard → Environment):

   | Key | Value |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `DB_HOST_URL` | `jdbc:postgresql://<host-from-step-1>/fintech_lending` (rebuild the Internal Database URL into JDBC form — see note below) |
   | `DB_USERNAME` | from the database's **Connections** tab |
   | `DB_PASSWORD` | from the database's **Connections** tab |
   | `JWT_SECRET` | a long random string, e.g. from `openssl rand -base64 48`. Signs login tokens — required in production, don't reuse the local dev default. |
   | `CORS_ALLOWED_ORIGINS` | leave blank for now — you'll set this in step 4 once the frontend has a URL |

   **Note on `DB_HOST_URL`:** Render gives you a `postgres://` style URL, but Spring
   needs `jdbc:postgresql://`. Render's database page also lists Host, Port, and
   Database name separately — build the value as:
   ```
   jdbc:postgresql://<Host>:<Port>/<Database>
   ```

4. Click **Create Web Service**. First deploy takes a few minutes (Docker build +
   Maven). Watch the logs for `Started FintechLendingApplication`.
5. Once live, Render gives you a URL like `https://fintech-lending-api.onrender.com`.
   Test it: open `https://fintech-lending-api.onrender.com/swagger-ui.html`.

---

## 3. Deploy the frontend

1. **New** → **Static Site** → connect your `fintech-lending-frontend` GitHub repo.
2. Build settings:
   - **Build command:** `npm install && npm run build`
   - **Publish directory:** `dist`
3. Add an environment variable:

   | Key | Value |
   |---|---|
   | `VITE_API_BASE_URL` | the backend URL from step 2, e.g. `https://fintech-lending-api.onrender.com` |

4. Click **Create Static Site**. Render gives you a URL like
   `https://lending-desk.onrender.com`.

---

## 4. Connect them (CORS)

Now that the frontend has a live URL, go back to the **backend's** environment
variables on Render and set:

```
CORS_ALLOWED_ORIGINS=https://lending-desk.onrender.com
```

Save — Render will redeploy the backend automatically. Once that finishes, open your
frontend URL and the whole workflow (register → apply → decide → disburse) should work
end to end, live on the internet.

---

## A note on Render's free tier

Free web services on Render spin down after a period of inactivity and take ~30-60
seconds to wake up on the next request — expect the first request after idle time to be
slow. This is completely normal and fine for a portfolio/demo link; just know it isn't
"instant" the way a paid tier would be.

## Updating after changes

Both services auto-redeploy on every `git push` to the connected branch — no manual
redeploy step needed once this is set up.
