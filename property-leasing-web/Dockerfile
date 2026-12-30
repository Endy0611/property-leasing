# Build: docker build -t leasing-web property-leasing-web
FROM node:22-alpine AS deps
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci

FROM node:22-alpine AS build
WORKDIR /app
COPY --from=deps /app/node_modules node_modules
COPY . .
RUN npm run build

FROM node:22-alpine
WORKDIR /app
ENV NODE_ENV=production PORT=3001 HOSTNAME=0.0.0.0
RUN addgroup -S leasing && adduser -S leasing -G leasing
COPY --from=build --chown=leasing:leasing /app/.next/standalone ./
COPY --from=build --chown=leasing:leasing /app/.next/static .next/static
COPY --from=build --chown=leasing:leasing /app/public public
USER leasing
EXPOSE 3001
CMD ["node", "server.js"]
