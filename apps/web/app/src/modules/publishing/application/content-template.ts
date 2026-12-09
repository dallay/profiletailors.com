export type ContentTemplateText = {
  bodyText: string
  callToAction?: string | null
  signature?: string | null
}

export function composeContentTemplateText(template: ContentTemplateText): string {
  return [template.bodyText, template.callToAction, template.signature]
    .map((field) => field?.trim() ?? '')
    .filter((field) => field.length > 0)
    .join('\n\n')
}
