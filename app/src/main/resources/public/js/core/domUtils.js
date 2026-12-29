export function isTypingInFormField(event) {
  const tagName = event?.target?.tagName;
  return tagName === "INPUT"
      || tagName === "TEXTAREA"
      || tagName === "SELECT"
      || Boolean(event?.target?.isContentEditable);
}
