/**
 * Status color utility — shared contrast and color logic for status rendering.
 *
 * Responsibilities:
 *   1. Validate hex color strings (#RGB, #RRGGBB)
 *   2. Parse to RGB components
 *   3. Calculate WCAG relative luminance
 *   4. Choose readable foreground (dark vs white) for any background
 *   5. Return safe inline style objects for status badges
 *   6. Return neutral fallback for missing or invalid colors
 */

const HEX3_RE = /^#([0-9A-Fa-f]{3})$/
const HEX6_RE = /^#([0-9A-Fa-f]{6})$/

/**
 * Validate that a value is a safe, supported hex color.
 * Rejects gradients, var(), url(), rgba(), and malformed values.
 * @param {string} color
 * @returns {boolean}
 */
export function isValidColor(color) {
  if (typeof color !== 'string') return false
  const trimmed = color.trim()
  return HEX3_RE.test(trimmed) || HEX6_RE.test(trimmed)
}

/**
 * Parse a hex color string into { r, g, b } (0-255).
 * Returns null for invalid input.
 * @param {string} hex
 * @returns {{ r: number, g: number, b: number } | null}
 */
export function hexToRgb(hex) {
  if (typeof hex !== 'string') return null
  const trimmed = hex.trim()

  let match = trimmed.match(HEX3_RE)
  if (match) {
    const [r, g, b] = match[1].split('').map(c => parseInt(c + c, 16))
    return { r, g, b }
  }

  match = trimmed.match(HEX6_RE)
  if (match) {
    const r = parseInt(match[1].substring(0, 2), 16)
    const g = parseInt(match[1].substring(2, 4), 16)
    const b = parseInt(match[1].substring(4, 6), 16)
    return { r, g, b }
  }

  return null
}

/**
 * Convert an sRGB channel value (0-255) to linear light.
 * @param {number} c  0-255 integer
 * @returns {number}   0-1 linear value
 */
function srgbToLinear(c) {
  const s = c / 255
  return s <= 0.04045 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4)
}

/**
 * Calculate WCAG 2.x relative luminance from { r, g, b } (0-255).
 * @param {{ r: number, g: number, b: number }} rgb
 * @returns {number}  0-1
 */
export function relativeLuminance({ r, g, b }) {
  return 0.2126 * srgbToLinear(r) + 0.7152 * srgbToLinear(g) + 0.0722 * srgbToLinear(b)
}

/**
 * Contrast ratio between two luminance values (WCAG formula).
 * @param {number} l1
 * @param {number} l2
 * @returns {number}  1-21
 */
export function contrastRatio(l1, l2) {
  const lighter = Math.max(l1, l2)
  const darker = Math.min(l1, l2)
  return (lighter + 0.05) / (darker + 0.05)
}

// Foreground candidates
const DARK_TEXT = '#0F172A'   // --color-text (deep slate)
const WHITE_TEXT = '#FFFFFF'

// Precompute luminances for candidates
const DARK_LUMINANCE = relativeLuminance(hexToRgb(DARK_TEXT))
const WHITE_LUMINANCE = relativeLuminance(hexToRgb(WHITE_TEXT))

/**
 * Choose readable foreground text color for a given background hex.
 * Compares contrast ratios for dark (#0F172A) and white (#FFFFFF)
 * against the background and returns the higher-contrast candidate.
 *
 * @param {string} bgHex  e.g. '#047857'
 * @returns {string}       '#0F172A' or '#FFFFFF'
 */
export function readableForeground(bgHex) {
  const rgb = hexToRgb(bgHex)
  if (!rgb) return DARK_TEXT // fallback to dark text for invalid colors

  const bgLum = relativeLuminance(rgb)
  const darkContrast = contrastRatio(bgLum, DARK_LUMINANCE)
  const whiteContrast = contrastRatio(bgLum, WHITE_LUMINANCE)

  return whiteContrast >= darkContrast ? WHITE_TEXT : DARK_TEXT
}

/**
 * Determine if a background color is "light" enough to need a visible border.
 * @param {string} bgHex
 * @returns {boolean}
 */
export function needsBorder(bgHex) {
  const rgb = hexToRgb(bgHex)
  if (!rgb) return true
  return relativeLuminance(rgb) > 0.85
}

/**
 * Build an inline style object for a status badge.
 *
 * Returns CSS properties for:
 *   - backgroundColor from the status data color
 *   - color (foreground text) calculated for contrast
 *   - border for very light backgrounds
 *
 * Falls back to design-token-based neutral styles for invalid/missing colors.
 *
 * @param {string|null|undefined} color  Hex color from status data
 * @returns {{ style: object, isFallback: boolean }}
 */
export function statusBadgeStyle(color) {
  if (!color || !isValidColor(color)) {
    return {
      style: {
        backgroundColor: 'var(--color-surface-muted)',
        color: 'var(--color-text)',
        border: '1px solid var(--color-border)',
      },
      isFallback: true,
    }
  }

  const trimmed = color.trim()
  const fg = readableForeground(trimmed)
  const style = {
    backgroundColor: trimmed,
    color: fg,
  }

  if (needsBorder(trimmed)) {
    style.border = '1px solid var(--color-border)'
  }

  return { style, isFallback: false }
}
