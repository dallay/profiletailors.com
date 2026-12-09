import { describe, expect, it } from 'vitest'
import { composeContentTemplateText } from './content-template'

describe('composeContentTemplateText', () => {
  it('joins body, call to action, and signature with blank lines', () => {
    expect(
      composeContentTemplateText({
        bodyText: 'A practical post',
        callToAction: 'Read the full article',
        signature: 'Profile Tailors',
      }),
    ).toBe('A practical post\n\nRead the full article\n\nProfile Tailors')
  })

  it('omits empty optional fields and trims each included field', () => {
    expect(
      composeContentTemplateText({
        bodyText: '  A practical post  ',
        callToAction: '  ',
        signature: '  Profile Tailors  ',
      }),
    ).toBe('A practical post\n\nProfile Tailors')
  })
})
