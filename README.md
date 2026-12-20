# spring-runtime-bean-swap

A Spring Boot example that changes a bean's behavior at runtime, with no restart, using Spring AOP's `HotSwappableTargetSource`. A pricing service switches between a standard strategy and a Black Friday strategy through a REST API, while the controller keeps the same injected reference.

Pricing is the example. The same pattern works for any bean behind an interface, such as a payment gateway or a mail sender. `ARTICLE.md` has a short recipe.

It switches between objects that are already available to the application, or to new objects built while the app runs. It does not reload edited Java code.

## How it works

```
Controller -> PricingPolicy proxy -> StandardPricing
                (swap)
Controller -> PricingPolicy proxy -> BlackFridayPricing
```

The controller holds the same proxy all the time. `swap()` changes the object behind it.

## Structure

```
com.example.hotswap.pricing
  domain        PricingPolicy, PriceQuote, PricingStrategy (sealed), StandardPricing, BlackFridayPricing
  application   PricingStrategySwitcher (the swap call), PricingStrategies (lookup by name), UnknownStrategyException
  config        PricingConfiguration: HotSwappableTargetSource and the proxy, PricingProperties
  web           PricingController, ApiExceptionHandler
```

The important line, in `PricingStrategySwitcher`:

```java
targetSource.swap(next);
```

The proxy implements `PricingPolicy`, not the sealed `PricingStrategy`, because a JDK proxy cannot implement a sealed interface.

## Configuration

The strategy active at startup comes from `application.yml`:

```yaml
app:
  pricing:
    initial-strategy: standard   # standard or blackfriday
```

Override it per run, for example `--app.pricing.initial-strategy=blackfriday`. A name that does not exist stops the app at startup. Editing the file does not change a running app: changing it live is what `POST /api/v1/pricing/{strategy}` is for.

## Try it

```powershell
mvn spring-boot:run
```

| Call | Result |
|---|---|
| `GET /api/v1/prices` | `{"strategy":"standard","price":100.00}` |
| `POST /api/v1/pricing/blackfriday` | `204 No Content` |
| `GET /api/v1/prices` | `{"strategy":"blackfriday","price":70.00}` |
| `POST /api/v1/pricing/standard` | `204 No Content` |
| `POST /api/v1/pricing/nope` | `400`, problem+json: `Unknown pricing strategy: nope` |

`GET /api/v1/prices?base=19.99` prices another amount. `base` defaults to 100.00, must be positive, and may have at most 2 decimals; otherwise the answer is a problem+json 400.

```powershell
mvn test
```

## Not the same as @RefreshScope

`@RefreshScope` (Spring Cloud) rebuilds a bean from refreshed configuration when you trigger a refresh. `HotSwappableTargetSource` (`spring-aop`) replaces a bean with an object you provide in code, with no Spring Cloud dependency. Use `@RefreshScope` when configuration should drive the rebuild, and this class when you choose the replacement. `ARTICLE.md` has a comparison table. This project does not use `@RefreshScope`.

## Limits

- The swap is local to one instance and is not saved. A restart goes back to `app.pricing.initial-strategy`.
- It swaps only when you call `swap()`. It is not failover.
- Strategies must be stateless and safe to use concurrently. A request already running on the old strategy can finish after a swap.
- If an old target owns connections or threads, clean it up yourself.
- If you only need two in-memory strategies, an `AtomicReference<PricingPolicy>` is simpler. This class is useful when callers must keep the same Spring-injected proxy.
