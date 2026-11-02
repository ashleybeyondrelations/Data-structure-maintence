# User-guide screenshots

Captured from the running local application on November 2, 2026, using its normal browser controls and disposable Studio credentials. Record examples are the existing Parent/Child test data and the retained user-guide example. Login is shown before any credentials were entered. The new-container dialog is an unsaved draft that was cancelled; the other definitions/values shown are saved examples.

- `raw/*.jpg`: untouched browser screenshots.
- `annotations.json` and `login-annotations.json`: highlight rectangles and numbered captions.
- `*.svg`: editable vector annotation layers referencing the corresponding raw screenshot.
- `*.png`: rendered figures embedded in USER_GUIDE.md.
- `render-manifest.json`: figure dimensions, callout counts and original screenshot hashes.

UI text, values and control states are not reconstructed or replaced. Highlights and explanatory legends are added around the original screenshot. The screenshots retain the interface's current wording, including the old “Apply generated view” label; the guide explains the native-table behavior.

To rebuild the figures from the repository root:

```sh
python3 tools/render_guide_annotations.py
```

This documentation-only helper requires Pillow (for reading image dimensions) and ImageMagick's `convert` (for rendering SVG). These are separate from the application dependencies. It does not open the app, change metadata/data, run business actions or call an image/LLM service. Capture and annotation of the guide are not part of the regression suite.
