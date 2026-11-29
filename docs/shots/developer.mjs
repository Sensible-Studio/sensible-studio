// The pictures of the developer guide (developer/*.md).
// On the instance: the Weekender demo (its components, bundles and site configuration are what the consoles show).
const info = `'INFO ' + location.pathname + ' | ' + [...document.querySelectorAll('button,[role=tab],[role=menuitem],[role=switch],input,select,textarea')].filter(e=>{const r=e.getBoundingClientRect();return r.width>0&&r.y>44&&r.y<900}).map(e=>(e.getAttribute('aria-label')||e.textContent.trim().slice(0,24))).filter(Boolean).slice(0,60).join(' | ')`;
const page = (name, url, shot, more = []) => ({ name, steps: [{ goto: url }, { wait: 3500 }, { log: info }, { shot }, ...more] });

export default [
  page('tools', '/studio/start.html#tools/developer', 'developer-tools'),
  page('webconsole', '/studio/start.html#tools/console', 'developer-webconsole'),
  page('packages', '/bin/packages.html/io.sensiblestudio', 'developer-packages', [{ click: { text: 'io.sensiblestudio' } }, { wait: 2500 }, { log: info }, { shot: 'developer-packages-group' }]),
  page('bundles', '/system/console/bundles', 'developer-bundles'),
  page('configuration', '/system/console/configMgr', 'developer-configuration'),
  page('configuration-entry', '/system/console/configMgr/io.sensible.studio.linkchecker.impl.LinkChecker', 'developer-configuration-entry'),
  page('confbrowser', '/bin/browser.html/conf/weekender/settings/wcm/templates', 'developer-confbrowser'),
  page('installer', '/system/console/osgi-installer', 'developer-installer'),
  page('resolver', '/system/console/jcrresolver', 'developer-resolver'),
  page('jobs', '/mnt/overlay/granite/async/content/asyncjobs.html', 'developer-jobs'),
  page('components', '/libs/wcm/core/content/sites/components.html', 'developer-components', [{ click: { text: 'Byline' } }, { wait: 3000 }, { log: info }, { shot: 'developer-component' }]),
  page('siteconfig', '/studio/siteconfig.html/content/weekender', 'developer-siteconfig', [{ click: { text: 'Data Layer' } }, { wait: 1500 }, { log: info }, { shot: 'developer-siteconfig-entry' }]),
  page('health', '/studio/health.html', 'developer-health'),
  page('repository', '/bin/browser.html/apps/weekender/components/byline', 'developer-repository'),
  page('ssl', '/security/ssl.html', 'developer-ssl'),
];
