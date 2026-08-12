.PHONY: test backend-test frontend-test backend-run frontend-dev

test: backend-test frontend-test

backend-test:
	cd backend && mvnw.cmd test

frontend-test:
	cd frontend && npm ci && npm test

backend-run:
	cd backend && mvnw.cmd spring-boot:run

frontend-dev:
	cd frontend && npm ci && npm run dev
