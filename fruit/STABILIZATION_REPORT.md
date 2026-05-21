# FruitBasket Project — Stabilization Report

**Last Updated:** May 21, 2026  
**Status:** Application stabilization **complete** (pre-DevOps)

---

## Executive summary

The FruitBasket Subscription Platform has been stabilized for **functional completeness**, **security**, **API consistency**, and **frontend–backend integration** before any DevOps work.

| Area | Estimate |
|------|----------|
| Phase 1 — Backend | ~95% |
| Phase 2 — Frontend | ~90% |
| Overall application quality | ~90% |

**Not in scope (by design):** Docker, Kubernetes, AWS, CI/CD, production deployment, monitoring infrastructure.

---

## Phase 1 — Backend (completed)

### Authentication & security
- JWT access vs refresh token types (`tokenType` claim)
- `/api/v1/auth/me` implemented; filter only skips public auth routes
- Refresh via `Authorization: Bearer <refreshToken>` with null-safe handling
- `ApiResponse` envelope on 401 (entry point)
- CORS restricted to configured origins
- Secrets externalized to environment variables (see `.env.example`)

### Data & business logic
- Flyway **V2**: `preferred_delivery_time`, unique `(subscription_id, delivery_date)`
- Order generation driven by **subscription schedules** (DAILY / WEEKLY / MONTHLY)
- Order items created with each order; default delivery address when missing
- Duplicate active subscription prevention (same user + fruit box)
- User entity: removed dangerous CASCADE ALL on orders/subscriptions

### APIs
| Endpoint group | Path |
|----------------|------|
| Auth | `/api/v1/auth/*` |
| Fruit boxes | `/api/v1/fruit-boxes` |
| Subscriptions | `/api/v1/subscriptions` |
| Orders | `/api/v1/orders` |
| Notifications | `/api/v1/notifications` |
| Payments | `/api/v1/payments` |
| Admin | `/api/v1/admin/dashboard`, `/analytics`, `/users`, `/reports` |

### Cross-cutting
- `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler`
- DTO validation on write endpoints; pagination via `PagedResponse.from()`
- Schedulers: order generation + expiry notifications (persisted + SMS, per-item try/catch)
- Redis cache on fruit boxes with eviction on mutations

---

## Phase 2 — Frontend (completed)

### Integration
- Axios refresh aligned with backend (header, not body)
- Session restore on reload when refresh token valid
- `VITE_API_URL` + `frontend/.env.example`
- API services aligned to `/api/v1/admin/*` and `/api/v1/payments/*`

### UX & validation
- `ErrorBoundary` mounted in `main.jsx`
- Login + Register: **react-hook-form** + **zod**
- Admin dashboard: live analytics/charts from API
- Toast errors on failed loads (no silent `.catch` on main dashboards)

---

## Local setup

```bash
# Backend
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=your-long-dev-secret
./mvnw clean compile
./mvnw spring-boot:run

# Frontend
cd frontend && npm install && npm run dev
```

Requires **MySQL** and **Redis** running. Flyway applies V1 + V2 on startup.

---

## Testing checklist

### Backend
- [ ] Register / login / refresh / `/auth/me`
- [ ] Subscribe (DAILY, WEEKLY, MONTHLY) — no duplicate active sub
- [ ] Paginated lists: fruit boxes, subscriptions, orders, notifications
- [ ] Admin mark subscription payment paid
- [ ] Scheduler order generation (check schedules for tomorrow)

### Frontend
- [ ] Login persists; reload after access token expiry uses refresh
- [ ] Register with validation errors
- [ ] Customer catalog + subscriptions
- [ ] Admin dashboard, payments, reports download

---

## Optional future work

- ShedLock for multi-instance schedulers
- Integration / API tests
- Redis graceful fallback when unavailable
- Profile edit API for customers

---

**Document version:** 2.0
