# AI-assisted form filling DX test project

A small Vaadin + Spring Boot app used to developer-experience (DX) test the new
AI-assisted form-filling feature.

## Running

```shell
export OPENAI_API_KEY=sk-...
./mvnw
```

Open http://localhost:8080. The AI components feature flag is enabled in
`src/main/resources/vaadin-featureflags.properties`.

## Layout

- `views/ExpenseFormView.java` — the **development view** participants edit. It
  has the finished form and chat panel; the AI is not wired up yet.
- `solutions/` — reference solutions, one per task, each building on the
  previous. Served at `/solution/1` … `/solution/7` (facilitator reference; not
  meant for participants during the session).
- `support/` — shared bits kept out of the way: the `Expense` bean, a fake
  `ProjectService`, the `LLMProvider` factory, and the push-enabling `AppShell`.
