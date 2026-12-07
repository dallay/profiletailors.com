# UI Guidance Precedence

## Authority order

1. Applicable `PRODUCT.md` files own product facts and surface constraints. The product-wide visual
   identity is `Undecided`; no new brand palette, typography, or aesthetic is approved.
2. `.agents/DESIGN.md` records the former implementation and is not an active visual authority for
   new work.
3. `impeccable` owns the design process and quality review.
4. `shadcn-vue` owns shadcn-vue component and CLI guidance, not brand identity.
5. `frontend-design` provides generic inspiration only when the request permits it and does not set
   a permanent product-wide direction.

## Requirements

- A skill or external source does not override the applicable `PRODUCT.md` or an explicit user
  decision.
- `Undecided` visual direction remains open; do not infer a replacement from legacy tokens or
  generic recommendations.
- Component and accessibility constraints remain in force regardless of the visual direction.
- The precedence is maintained as ordinary design documentation, without a skill-format validator
  or dedicated CI gate.
