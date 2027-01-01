import DOMPurify from "dompurify";

const COLOR = [
  /^#[0-9a-f]{3,8}$/i,
  /^(rgb|hsl)a?\([\d\s.,%/]+\)$/i,
  /^[a-z]+$/i,
];
const SIZE = [/^(auto|0|\d{0,5}\.?\d{1,6}(px|pt|em|rem|%))$/i];
const SIZES = [/^((auto|0|\d{0,5}\.?\d{1,6}(px|pt|em|rem|%))\s*){1,4}$/i];
const KEYWORD = [/^[a-z-]+$/i];
// TinyMCE merges a border's width, style and color into this shorthand.
const BORDER = [
  /^\d{0,5}\.?\d{1,6}(px|pt|em|rem) [a-z]+ (#[0-9a-f]{3,8}|[a-z]+|(rgb|hsl)a?\([\d\s.,%/]+\))$/i,
];
const ALLOWED_TAGS = [
  "a", "address", "article", "aside", "b", "bdi", "bdo", "blockquote",
  "br", "caption", "cite", "code", "col", "colgroup", "dd", "del",
  "details", "div", "dl", "dt", "em", "figcaption", "figure", "footer",
  "h1", "h2", "h3", "h4", "h5", "h6", "header", "hgroup", "hr", "i",
  "img", "ins", "kbd", "li", "main", "mark", "nav", "ol", "p", "pre",
  "q", "rp", "rt", "ruby", "s", "samp", "section", "small", "span",
  "strike", "strong", "sub", "summary", "sup", "table", "tbody", "td",
  "tfoot", "th", "thead", "time", "tr", "u", "ul", "var", "wbr",
];
const ALLOWED_ATTRIBUTES = [
  "style", "href", "rel", "target", "title", "span", "alt", "height",
  "src", "width", "start", "type", "border", "cellpadding", "cellspacing",
  "colspan", "rowspan", "scope", "class",
];
const ALLOWED_STYLE_PROPERTIES: Record<string, RegExp[]> = {
  color: COLOR,
  "background-color": COLOR,
  border: BORDER,
  "border-collapse": KEYWORD,
  "border-color": COLOR,
  "border-style": KEYWORD,
  "border-width": SIZES,
  float: KEYWORD,
  height: SIZE,
  "list-style-type": KEYWORD,
  "margin-left": SIZE,
  "margin-right": SIZE,
  padding: SIZES,
  "padding-left": SIZE,
  "padding-right": SIZE,
  "text-align": KEYWORD,
  "text-decoration": KEYWORD,
  "vertical-align": KEYWORD,
  width: SIZE,
};

function sanitizeStyle(style: string): string {
  return style
    .split(";")
    .map((declaration) => declaration.trim())
    .filter((declaration) => {
      const colon = declaration.indexOf(":");
      if (colon === -1) return false;
      const property = declaration.slice(0, colon).trim().toLowerCase();
      const value = declaration.slice(colon + 1).trim();
      return ALLOWED_STYLE_PROPERTIES[property]?.some((pattern) =>
        pattern.test(value),
      );
    })
    .join(";");
}

DOMPurify.addHook("uponSanitizeAttribute", (node, data) => {
  if (data.attrName === "style") {
    const style = sanitizeStyle(data.attrValue);
    if (style) data.attrValue = style;
    else data.keepAttr = false;
  } else if (data.attrName === "class") {
    const tag = node.nodeName.toLowerCase();
    if (
      (tag !== "code" && tag !== "pre") ||
      !data.attrValue.split(/\s+/).some((className) =>
        className.startsWith("language-"),
      )
    ) {
      data.keepAttr = false;
    }
  } else if (
    data.attrName === "target" &&
    data.attrValue === "_blank"
  ) {
    node.setAttribute("rel", "noopener noreferrer nofollow");
  } else if (
    data.attrName === "src" &&
    data.attrValue.toLowerCase().startsWith("data:")
  ) {
    data.keepAttr = false;
  }
});

/**
 * Reduces post HTML to the markup the TinyMCE editor produces (plus what posts
 * written with the previous editor contain). Posts are rendered as raw HTML, so
 * this is what keeps scripts out of the page: don't add tags, attributes or
 * styles lightly.
 */
export function sanitizePostContent(html: string): string {
  const sanitized = DOMPurify.sanitize(html, {
    ALLOWED_TAGS,
    ALLOWED_ATTR: ALLOWED_ATTRIBUTES,
  });
  return sanitized.replace(
    /<(br|hr|img|col)(\s[^>]*)?>/gi,
    "<$1$2 />",
  );
}
