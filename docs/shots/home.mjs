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
  // the window: several tabs, two of them side by side
  { name: 'tabs', steps: [{ goto: '/sites.html/content/weekender/language-masters/en/magazine' }, { wait: 2500 },
    { key: 'Alt+t' }, { wait: 600 }, { key: 'Meta+k' }, { wait: 400 }, { type: 'Inbox' }, { wait: 900 }, { key: 'Enter' }, { wait: 1500 },
    { key: 'Alt+t' }, { wait: 600 }, { key: 'Meta+k' }, { wait: 400 }, { type: 'Tags' }, { wait: 900 }, { key: 'Enter' }, { wait: 1500 },
    { click: '.studio-tab' }, { wait: 1500 }, { key: 'Alt+\\' }, { wait: 800 },
    { key: 'Meta+k' }, { wait: 400 }, { type: 'Arctic Surfing' }, { wait: 1500 }, { log: `'PAL ' + [...document.querySelectorAll('[role=option]')].map(e=>e.textContent.trim().slice(0,50)).join(' | ')` },
    { key: 'Enter' }, { wait: 5000 }, { shot: 'home-tabs' }] },
  // Layout mode: the grid of a container, and the handles of a component
  { name: 'layout', steps: [{ goto: '/editor.html/content/weekender/language-masters/en.html' }, { wait: 4000 },
    { click: '[aria-label="Select another mode"]' }, { wait: 400 }, { click: { text: 'Layout', last: true } }, { wait: 1800 },
    { scroll: [760, 500, 500] }, { clickAt: [600, 500] }, { wait: 1000 }, { shot: 'home-layout' }] },
  // the dark theme, then back to the default one (the theme is kept with the user)
  { name: 'theme', steps: [{ goto: '/sites.html/content/weekender/language-masters/en/magazine' }, { wait: 2500 }, pick('Arctic Surfing'), { wait: 1500 },
    { click: '[aria-label="User"]' }, { wait: 400 }, { click: { text: 'Night Desk', contains: true } }, { wait: 800 }, { key: 'Escape' }, { wait: 600 },
    { shot: 'home-night' },
    { click: '[aria-label="User"]' }, { wait: 400 }, { click: { text: 'Proof', contains: true } }, { wait: 800 }, { key: 'Escape' }] },
];
