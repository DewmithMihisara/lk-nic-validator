# lk-nic-validator

A Java library for validating and parsing Sri Lankan National Identity Card (NIC) numbers.
Supports both the **old format** (9 digits + V/X, pre-2016) and the **new format** (12 digits, 2016 onwards).

[![Build & Test](https://github.com/DewmithMihisara/lk-nic-validator/actions/workflows/build.yml/badge.svg)](https://github.com/DewmithMihisara/lk-nic-validator/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.DewmithMihisara/lk-nic-validator)](https://central.sonatype.com/artifact/com.github.DewmithMihisara/lk-nic-validator)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## Installation

### Maven
```xml
<dependency>
    <groupId>com.github.DewmithMihisara</groupId>
    <artifactId>lk-nic-validator</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle
```groovy
implementation 'com.github.DewmithMihisara:lk-nic-validator:1.0.0'
```

## Usage

```java
import com.github.dewmithmihisara.lknicvalidator.NicValidator;
import com.github.dewmithmihisara.lknicvalidator.NicInfo;

// Validate
boolean valid = NicValidator.isValid("820149894V");  // true

// Parse — returns all encoded data
NicInfo info = NicValidator.parse("820149894V");
info.getBirthDate();  // 1982-01-14  (java.time.LocalDate)
info.getGender();     // "Male"
info.getFormat();     // NicFormat.OLD
info.getYear();       // 1982
info.getMonth();      // 1
info.getDay();        // 14

// Convenience methods
NicValidator.getGender("817659871V");       // "Female"
NicValidator.getBirthDate("198201409894");  // 1982-01-14
```

## NIC Format Reference

### Old NIC (pre-2016) — `YYDDDNNNNV`
| Position | Meaning |
|---|---|
| 1–2 | Birth year last 2 digits (1900 + YY) |
| 3–5 | Day of year + gender offset |
| 6–9 | Serial number |
| 10 | V (voter) or X (non-voter) |

### New NIC (2016+) — `YYYYDDDNNNNN`
| Position | Meaning |
|---|---|
| 1–4 | Birth year (4 digits) |
| 5–7 | Day of year + gender offset |
| 8–12 | Serial number |

**Gender encoding:** day-of-year ≤ 500 → Male; > 500 → Female (subtract 500 to get actual day).

## Examples

| NIC | Gender | Date of Birth |
|---|---|---|
| `820149894V` | Male | 14 Jan 1982 |
| `817659871V` | Female | 22 Sep 1981 |
| `198201409894` | Male | 14 Jan 1982 |
| `198176509871` | Female | 22 Sep 1981 |
| `790029871V` | Male | 2 Jan 1979 |

## Requirements

- Java 8 or higher

## License

MIT — see [LICENSE](LICENSE).
