# AI provider configuration

Supported providers in the application: Google Gemini, Groq, and OpenRouter Free. Model eligibility describes the app's routing policy, not a guarantee about an account's plan, quota or current provider availability.

## Setup

1. Open Settings, choose a provider, enter the key and select the main model. Each provider keeps its own key and models.
2. **Check key** authenticates the key and refreshes the supported model list without generating content. OpenRouter uses its authenticated `/key` endpoint because `/models` is public. This check does not attest the billing plan.
3. **Connect & save** sends a small JSON probe to each distinct selected post, comment, and image-text model. Shared model IDs are probed once. All three visible selections must be available before activation. Available usage is recorded; saving only occurs on success and switches off Demo. A successful key check reports an active connection only for the exact selected configuration outside Demo.
4. The primary model handles posts. The three task selectors are grouped together in the API card; **Usage statistics** expands only the legacy usage totals. Changing the primary model updates tasks still sharing it, while explicit task overrides are preserved. The image-text model translates the user's exact input into English when image search needs a fallback; it does not generate image pixels. If it shares the post model, the translation can be reused from the outline response. Otherwise, it is called lazily after the primary-language search is insufficient. Translation token usage is recorded. Demo does not call the LLM.
5. Illustrations use Google Images, Bing Images and then the anonymous Openverse API, followed by local templates. See WEB_IMAGE_SEARCH.md.


Unsaved key drafts are discarded when switching providers. The old OpenAI configuration remains in legacy storage but cannot be activated through this screen.

## Free-only policy

- Gemini and Groq use the curated IDs defined in `ApiProvider`; see [MODEL_CATALOG.md](MODEL_CATALOG.md). Saved eligible selections are retained. Availability is checked against the account API before activation.
- OpenRouter allows `openrouter/free` and `:free` text models with zero reported catalog fees. Refresh checks catalog pricing; requests also include zero prompt/completion/request price ceilings. The free router can choose different actual models across requests.
- Both old and newly saved caches are filtered and deduplicated; removed IDs are physically discarded from cached lists without changing credentials. OpenRouter caches from older app versions or older than 24 hours fall back to `openrouter/free` until **Check key** refreshes them. After a model refresh, selectors use only the filtered account catalog; reopening Settings does not append unavailable defaults or saved models. Account-specific access is tested before activation. Quota and billing plans can change after a check. A checked free-model catalog is not a statement about account billing; the app does not claim to verify Gemini/Groq account plans.
- Post-generation calls keep their configured provider. Gemini tries the preferred model first, then other eligible models in the cached account catalog (initial defaults if no cache exists). HTTP 404, 429 and selected transient 5xx errors permit model fallback in both standard and streaming calls; authentication/invalid requests stop model fallback. The weekly-report service can fail over to a different verified provider on HTTP 429 or 5xx. Paid image APIs are not part of the active image workflow. Web image search is independent of the text API configuration and falls back to local templates.

Probes request JSON in the prompt without requiring optional structured-output parameters. Plain JSON and fenced JSON are accepted, with a strict boolean `ok: true`. Groq `reasoning_effort: low` is sent only to GPT-OSS models. OpenRouter zero-price routing remains enforced.

## Storage and compatibility

Keys use AES-GCM with Android Keystore. Encryption must finish before preferences are changed; an encryption failure aborts the save. New ciphertext uses an `AES2:` marker. Existing AES/XOR configurations can be read for migration but must be rechecked before activation. Secret preferences are excluded from cloud backup and device transfer.

Connection checks are bound to the exact provider, key, and three model selections. Each production LLM HTTP attempt is now recorded independently in the local usage ledger, including connection probes, retries and interrupted streams. GET authentication/model-list requests do not create token records. Day/month/all-time totals sum API-reported tokens; missing usage remains unknown rather than zero. API-reported costs and published-price estimates are displayed separately, with request coverage. Historic preference counters are retained as legacy estimates and excluded from new totals. See [F789_ACCEPTANCE.md](archive/F789_ACCEPTANCE.md) for accounting rules, price sources and acceptance results.

See [MODEL_CATALOG.md](MODEL_CATALOG.md) for the catalog represented by the source code and its account-filtering rules.

## Validation

- `ApiProviderTest`: provider boundaries, free-model eligibility, zero-fee catalog parsing and OpenRouter zero-price routing.
- `ApiConfigurationStorageTest` (Android): provider isolation, encrypted storage, legacy migration, invalid save preservation, and exact key/model verification identity.
- `ApiSettingsUiTest` (Android): switching providers loads the correct model catalog without copying an unsaved key into another provider.

Live acceptance still requires real free-tier accounts: test every provider with valid/invalid keys, unavailable models, exhausted quota, offline mode and a real streaming generation. Do not commit test credentials.

References:

- [Gemini models](https://ai.google.dev/api/models)
- [Groq models](https://console.groq.com/docs/models)
- [Groq model retirement dates](https://console.groq.com/docs/deprecations)
- [Gemini/Gemma pricing](https://aistudio.google.com/docs/pricing)
- [OpenRouter models](https://openrouter.ai/docs/api/api-reference/models/get-models)
- [OpenRouter price ceilings](https://openrouter.ai/blog/tutorials/how-to-get-the-lowest-cost-llm-inference-on-openrouter/)
