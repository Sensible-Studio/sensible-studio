// The pictures of the presentation site (docs/home/en/images): shot with --out, then copied there.
//   node docs/tools/shots.mjs --url http://localhost:4532 --out /tmp/home home
// On the instance: the Weekender demo with its own texts (see the docs' test instance).
const pick = (title) => ({ click: `label:has(input[aria-label="Select ${title}"])` });
export default [
  { name: 'editor', steps: [{ goto: '/editor.html/content/weekender/language-masters/en/magazine/arctic-surfing.html' }, { wait: 5000 },
    // the test instance keeps an annotation on this page for the docs' pictures: not in this one
    // the test instance keeps an annotation on this page for the docs' pictures: not in this one
    { eval: `document.querySelectorAll('.studio-annotate').forEach((e) => { e.style.display = 'none'; })` }, { wait: 800 }, { shot: 'home-editor' }] },
  { name: 'pages', steps: [{ goto: '/sites.html/content/weekender/language-masters/en/magazine' }, { wait: 3000 }, pick('Arctic Surfing'), { wait: 2500 }, { shot: 'home-pages' }] },
  { name: 'media', steps: [{ goto: '/assets.html/content/dam/weekender-shared/en/magazine/arctic-surfing' }, { wait: 4000 }, { shot: 'home-media' }] },
  { name: 'fragment', steps: [{ goto: '/editor.html/content/dam/weekender-shared/en/magazine/arctic-surfing/aloha-spirits-in-northern-norway' }, { wait: 4500 }, { shot: 'home-fragment' }] },
];
