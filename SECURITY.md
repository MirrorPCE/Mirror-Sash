# Security Policy

## Reporting a Vulnerability

Please report security vulnerabilities, privacy-redaction bypasses, or safety-tier policy issues privately to:

- **Email**: `security@mirrorpce.com`

Do **not** open public GitHub Issues with exploitable reproduction payloads or unredacted personal data.

## Security Guarantees of `router-api`

1. **Fail-Closed Defaults**: `FallbackPilot` always returns `Abstain` (never blind clicks), and `FallbackRouter` always runs deterministic regex PII redaction before marking `leakGuardPassed = true`.
2. **Zero Raw PII on Pilot Contract**: `PilotDecision` permits only `#FILL_*#` placeholder keys in `fillKey` and forbids raw sensitive literals.
3. **Human-in-the-Loop Redlines**: Payments, deletions, password/verification inputs, and privacy consents always trigger `SafetyHandoff` / `T2_CONFIRM_REQUIRED`; outbound messages require explicit confirmation (`send_commit`).

For full pre-release audit boundaries and verified prerequisites, see [https://mirrorpce.com/trust](https://mirrorpce.com/trust).
