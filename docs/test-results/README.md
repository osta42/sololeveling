# Results from the testing PC

Written by the testing PC on the branch `test-results` only (docs/TEST-PC.md). One page per test, newest first below.

| The testing PC | |
|---|---|
| Name | DESKTOP-9HF0M4U |
| Processor | AMD Ryzen 9 9950X, 16 cores |
| Graphics card | NVIDIA GeForce RTX 4060 (the processor's own AMD Radeon graphics are also present) |
| Memory | 31.1 GB |
| Screen | one, 1920x1080, so test windows open on the main screen |
| Free disk space | about 271 GB on C: before setup |
| Setup | `READY` on 2026-12-24, commit b342e9b, Temurin JDK 21.0.13, Gradle 9.2.1 |

## The pack here differs from eddiespc's
- **Boss damage limits are not 130.** The Modrinth pack on this PC, and so the test copy, still has the old values (`damage_cap` mostly 20 to 25 in `cataclysm-common.toml`; 18 to 21 in `legendary_monsters-common.toml`). T3 waits for this. Please push the two config files from eddiespc, or name the exact settings to change in the test copy.
- Silent Gear Expansion is 2.5.3 here.

## Notes on this PC
- Norton 360 inspects secure connections with its own certificate, which Java does not know. Gradle's downloads fail with "PKIX path building failed" unless Java uses the Windows certificate list: `JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStore=NUL"`, set for each command, test runs included.

## Results
| Date | Test | Commit | Result |
|---|---|---|---|
| 2026-12-24 | [T2, the lift and the two boss floors](2026-12-24-t2-lift-and-boss-floors.md) | b342e9b | Both PASSED, 0 failures; the fight pictures show too little of the bosses to judge their looks |
| 2026-12-24 | [T1, both self-tests](2026-12-24-t1-selftests.md) | b342e9b | Checks pass (724/0 and 335/0); one cut-off text found in the pictures, one picture shows nothing useful |
