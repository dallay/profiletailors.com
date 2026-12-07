---
name: Profile Tailors
version: "2.0"
description: "Design system for Profile Tailors dashboard app (apps/web/app) built on shadcn-vue preset a2YOAc (reka-vega, Inter, neutral OKLCH surfaces with crimson primary accent). Marketing and admin surfaces remain on legacy styling until explicitly migrated."

preset:
  provider: "shadcn-vue"
  code: "a2YOAc"
  style: "reka-vega"
  baseColor: "neutral"
  font: "Inter"
  iconLibrary: "lucide"
  menuColor: "default-translucent"
  menuAccent: "subtle"
  pointer: true

colors:
  light:
    background: "oklch(1 0 0)"
    foreground: "oklch(0.145 0 0)"
    card: "oklch(1 0 0)"
    card-foreground: "oklch(0.145 0 0)"
    popover: "oklch(1 0 0)"
    popover-foreground: "oklch(0.145 0 0)"
    primary: "oklch(0.505 0.213 27.518)"
    primary-foreground: "oklch(0.971 0.013 17.38)"
    secondary: "oklch(0.967 0.001 286.375)"
    secondary-foreground: "oklch(0.21 0.006 285.885)"
    muted: "oklch(0.97 0 0)"
    muted-foreground: "oklch(0.556 0 0)"
    accent: "oklch(0.97 0 0)"
    accent-foreground: "oklch(0.205 0 0)"
    destructive: "oklch(0.577 0.245 27.325)"
    destructive-foreground: "oklch(0.985 0 0)"
    border: "oklch(0.922 0 0)"
    input: "oklch(0.922 0 0)"
    ring: "oklch(0.708 0 0)"
    sidebar: "oklch(0.985 0 0)"
    sidebar-foreground: "oklch(0.145 0 0)"
    sidebar-primary: "oklch(0.577 0.245 27.325)"
    sidebar-primary-foreground: "oklch(0.971 0.013 17.38)"
    sidebar-accent: "oklch(0.97 0 0)"
    sidebar-accent-foreground: "oklch(0.205 0 0)"
    sidebar-border: "oklch(0.922 0 0)"
    sidebar-ring: "oklch(0.708 0 0)"
  dark:
    background: "oklch(0.145 0 0)"
    foreground: "oklch(0.985 0 0)"
    card: "oklch(0.205 0 0)"
    card-foreground: "oklch(0.985 0 0)"
    popover: "oklch(0.205 0 0)"
    popover-foreground: "oklch(0.985 0 0)"
    primary: "oklch(0.444 0.177 26.899)"
    primary-foreground: "oklch(0.971 0.013 17.38)"
    secondary: "oklch(0.274 0.006 286.033)"
    secondary-foreground: "oklch(0.985 0 0)"
    muted: "oklch(0.269 0 0)"
    muted-foreground: "oklch(0.708 0 0)"
    accent: "oklch(0.269 0 0)"
    accent-foreground: "oklch(0.985 0 0)"
    destructive: "oklch(0.704 0.191 22.216)"
    destructive-foreground: "oklch(0.985 0 0)"
    border: "oklch(1 0 0 / 10%)"
    input: "oklch(1 0 0 / 15%)"
    ring: "oklch(0.556 0 0)"
    sidebar: "oklch(0.205 0 0)"
    sidebar-foreground: "oklch(0.985 0 0)"
    sidebar-primary: "oklch(0.637 0.237 25.331)"
    sidebar-primary-foreground: "oklch(0.971 0.013 17.38)"
    sidebar-accent: "oklch(0.269 0 0)"
    sidebar-accent-foreground: "oklch(0.985 0 0)"
    sidebar-border: "oklch(1 0 0 / 10%)"
    sidebar-ring: "oklch(0.556 0 0)"

typography:
  sans: "'Inter', 'Inter Variable', ui-sans-serif, system-ui, sans-serif"
  heading: "var(--font-sans)"
  mono: "'Space Mono', ui-monospace, SFMono-Regular, Menlo, monospace"

radius:
  base: "0.625rem"
  sm: "calc(var(--radius) * 0.6)"
  md: "calc(var(--radius) * 0.8)"
  lg: "var(--radius)"
  xl: "calc(var(--radius) * 1.4)"
  2xl: "calc(var(--radius) * 1.8)"
---

# Profile Tailors — Design System

## Current status and precedence

- **`apps/web/app` (Dashboard SPA):** Approved visual direction uses **shadcn-vue preset `a2YOAc`**
  (`reka-vega` style, `Inter` typography, neutral OKLCH surface hierarchy, crimson primary accent,
  `default-translucent` menus, `pointer: true`, Lucide icons).
- **`apps/web/marketing` and `apps/web/admin`:** Visual alignment remains `Undecided`; they retain
  their existing styling until explicitly migrated.

For design work, resolve guidance in this order:

1. Applicable `PRODUCT.md` files own product facts and surface constraints.
2. This `.agents/DESIGN.md` defines the approved tokens and visual conventions for `apps/web/app`.
3. `shadcn-vue` owns component primitives, composition, semantic tokens, and CLI rules.
4. `impeccable` owns design process, UI critique, audit, and polish.
5. `frontend-design` provides generic inspiration only when explicitly requested.

## Philosophy

1. **Minimalist, functional clarity:** Favor quiet neutral surfaces, crisp borders, and clear
   visual hierarchy over decorative chrome.
2. **Compose shadcn-vue primitives:** Use `DropdownMenu`, `Alert`, `AlertDialog`, `Sonner`,
   `Dialog`, `Card`, `Badge`, `Separator`, and `Button` with built-in variants instead of
   hand-rolled overlays or custom styled boxes.
3. **Semantic tokens everywhere:** Always reference semantic Tailwind classes (`bg-background`,
   `bg-popover`, `text-foreground`, `text-muted-foreground`, `border-border`, `bg-primary`) rather
   than raw hex values or manual `dark:` overrides.
4. **Both modes are first-class:** Light (`:root`) and Dark (`.dark`) modes are defined with OKLCH
   tokens in `apps/web/app/src/assets/main.css` and toggled on `document.documentElement`.

## Color System

All dashboard tokens are defined in OKLCH in `apps/web/app/src/assets/main.css` and mapped directly
into Tailwind v4 `@theme inline` (`--color-background: var(--background)`):

- **Neutral surfaces:** `--background`, `--card`, `--popover`, `--muted`, `--sidebar`
- **Text hierarchy:** `--foreground`, `--card-foreground`, `--popover-foreground`, `--muted-foreground`
- **Primary / Accent:** Crimson primary (`--primary`) reserved for primary actions and active emphasis;
  subtle neutral `--accent` for hover/selected menu items
- **Borders & Inputs:** Subtle translucent borders in dark mode (`oklch(1 0 0 / 10%)`) and clean
  neutral hairlines in light mode (`oklch(0.922 0 0)`)
- **Destructive:** `--destructive` / `--destructive-foreground` for errors and destructive confirmations

## Typography

| Role        | Font Stack                                                  | Use                                   |
|-------------|-------------------------------------------------------------|---------------------------------------|
| **UI/Body** | `'Inter', 'Inter Variable', ui-sans-serif, system-ui`       | Headings, navigation, controls, body  |
| **Mono**    | `'Space Mono', ui-monospace, SFMono-Regular, monospace`     | Technical metadata, shortcuts, hashes |

- Prefer sentence case for body copy, toasts, and helper text.
- Avoid all-caps monospace labels for standard UI controls, buttons, or menu headers.

## Component Conventions

- **Menus & Popovers:** Use shadcn-vue `DropdownMenu` with compact icon + label rows,
  `DropdownMenuSub` for nested settings (theme, language), `DropdownMenuSeparator`, and subtle
  `DropdownMenuLabel` sections. Keep overlays lightweight and scannable (Linear-inspired density).
- **Feedback & Interrupts:**
  - Use `vue-sonner` (`<Toaster />` from `@/components/ui/sonner` + `vue-sonner/style.css`) for
    transient notifications.
  - Use `Alert` for persistent inline status or prerequisite callouts (e.g., no channels connected).
  - Use `AlertDialog` for blocking prerequisites or destructive confirmations with a clear primary
    action (`[Verb] + [Noun]`).
- **Icons:** `@lucide/vue`, inheriting text color; let shadcn-vue component CSS manage icon sizing.
- **Spacing & Layout:** Prefer `flex` + `gap-*` over `space-y-*` / `space-x-*`, and `size-*` for
  equal dimensions.

## Motion & Accessibility

- WCAG 2.2 Level AA floor across all interactive states, contrast, keyboard navigation, and focus
  rings (`outline-ring/50`).
- Respect `prefers-reduced-motion: reduce`.
- Interactive buttons and `[role="button"]` use `cursor: pointer` (`pointer: true`).
- Bilingual EN/ES copy lives in `apps/web/app/src/shared/i18n/locales/` — never hardcode strings
  and avoid fixed-width containers that truncate Spanish labels.

## Voice & Content

- **Action Naming:** `[Verb] + [Noun]` (e.g., `Connect channel`, `Delete post`).
- **Error Messages:** State what happened and what to do next.
- **Toasts:** Specific, concise, no trailing period, avoid filler words like "successfully".
