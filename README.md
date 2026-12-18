# Vikas Taank — Engineering Beyond Code

**Java Solution Architect · Engineering Leader · Systems Thinker · Technical Illustrator · Author**

I design secure, scalable and resilient distributed systems, with 21+ years of experience in enterprise engineering. My background spans banking, insurance and telecommunications, with deep expertise in Java concurrency, JVM performance, reactive microservices and cloud-native modernization. B.Tech., IIT Roorkee.

## Visual Architecture Atlas

[**Explore the illustrated microservices journey →**](https://youtalkingtome.github.io/vikastaank.github.io/illustrations.html)

![Loose coupling and database per service, a hand-drawn architecture illustration](atlas-loose-coupling.png)

I use drawings to make complex systems understandable. This visual collection gathers 14 illustrations from my 2024 Medium series into four progressive chapters: design principles, container packaging, scaling and independent deployment, and safe rollout strategies. Every illustration is archived alongside the gallery in this repository.

## Visual Algorithm Atlas

[**Explore Algorithms, Illustrated →**](https://youtalkingtome.github.io/vikastaank.github.io/algorithms.html)

![The largest container problem: comparing pillar heights and the winning area](algo-container-pointers.png)

Twenty-four original illustrations from seven April 2024 *Al·go·rith·mic Problems* articles, progressively arranged into five chapters: scanning and accumulation, matching and counting, sliding windows, two pointers, and arrays versus linked lists. The sketches are preserved; accompanying explanations clarify algorithm invariants, complexity, and edge cases. [Java examples and executable checks](AlgorithmIllustrations.java) can be run with Java 17+ using `java AlgorithmIllustrations.java`.

## Visual Java Concurrency Atlas

[**Explore Java Concurrency, Illustrated →**](https://youtalkingtome.github.io/vikastaank.github.io/concurrency.html)

![Original kitchen analogy showing structured task scopes](concurrency-scope-overview.png)

Twenty original visual assets from seven November–December 2024 articles, expanded to nine chapters: memory model, shared state, thread coordination, CompletableFuture and virtual threads, task lifecycle, structured concurrency, executor tuning, contention, and queue selection. [Java 21 foundations examples](ConcurrencyFoundations.java) were source-launcher tested. The original drawings are preserved with editorial notes, version-specific API references, and companion Java examples (stable executor checks tested). [Executor examples](ConcurrencyIllustrations.java) run on Java 21 with `java ConcurrencyIllustrations.java`; [historical preview examples](StructuredConcurrencyPreview.java) can be run with a full matching JDK, for example `java --enable-preview --source 23 StructuredConcurrencyPreview.java` on JDK 23 (documentation-reviewed, not runtime-tested here). The historical API corresponds to the Java 23 articles; preview syntax varies by release.

## Visual AWS Cloud Atlas

[**Explore Cloud, Illustrated →**](https://youtalkingtome.github.io/vikastaank.github.io/cloud.html)

![Original illustrated client-side regional routing and DynamoDB replication](cloud-global-routing.png)

Fourteen original illustrations from ten March 2025 *Cloud Fundamentals* articles, in five chapters: EC2 recovery and availability, stable networking endpoints, DynamoDB keys and indexes, streams and global tables, and AWS Lambda concurrency. AWS reference additions cover recovery objectives, current recovery behavior, IMDSv2, endpoint trade-offs, idempotent stream processing, MREC versus MRSC, and a Lambda concurrency estimator. Original artwork is preserved; editorial notes correct historical terminology. The examples are educational and were not deployed to AWS.

## Visual Docker Engineering Atlas

[**Explore Docker, Illustrated →**](https://youtalkingtome.github.io/vikastaank.github.io/docker.html)

![Original Dockerfile sketch from the architecture atlas](atlas-dockerfile.png)

Adapted from the March 2026 Docker writings, in five chapters: Linux isolation, image and container layers, build efficiency, runtime configuration, and security. Three existing Docker artwork assets are reused without double-counting the 72 distinct original illustrations. New editorial diagrams, a cache-invalidation model, an illustrative JVM memory-budget calculator, Docker reference links and a [Java + Docker lab](DockerJavaLab.zip) accompany the content. The Java source is independently runnable; Docker build and deployment were not tested here.

## Engineering portfolio

This repository hosts my professional portfolio: original architecture blueprints, production engineering lessons, technical publications and a public-facing résumé.

- **Container engineering:** Reduced a Java Docker image from 600 MB to 150 MB (75% smaller) using multi-stage builds and a lean runtime image, as reported in my published article.
- **JVM performance:** Stabilizing production container memory through heap diagnostics, right-sizing and migration to Java 25 with Generational ZGC.
- **Concurrency:** Designing S3-backed configuration refreshes using immutable snapshots, safe publication and request-level consistency.
- **Application security:** CRLF injection and HTTP response splitting analysis, secure API design, validation and trust-boundary testing.
- **Cloud architecture:** Resilient event-driven microservices, idempotency, failure isolation and distributed-system trade-offs.

## Explore

- [Visual Docker Engineering Atlas](https://youtalkingtome.github.io/vikastaank.github.io/docker.html)
- [Visual AWS Cloud Atlas](https://youtalkingtome.github.io/vikastaank.github.io/cloud.html)
- [Visual Java Concurrency Atlas](https://youtalkingtome.github.io/vikastaank.github.io/concurrency.html)
- [Visual Algorithm Atlas](https://youtalkingtome.github.io/vikastaank.github.io/algorithms.html)
- [Visual Architecture Atlas](https://youtalkingtome.github.io/vikastaank.github.io/illustrations.html)
- [Portfolio website](https://youtalkingtome.github.io/vikastaank.github.io/)
- [Public résumé](resume.pdf)
- [Medium publications](https://medium.com/@vikas.taank_40391)
- [LinkedIn](https://www.linkedin.com/in/vikas-taank-02746940/)
- [GitHub profile](https://github.com/youtalkingtome)

The architecture examples are independent reference designs, not proprietary employer implementations. Company-confidential information, internal source code and private production metrics are intentionally excluded.