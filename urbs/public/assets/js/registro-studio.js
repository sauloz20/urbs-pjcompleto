/* Independent UI enhancement. Existing registro.js owns map, API and submission. */
document.addEventListener('DOMContentLoaded', () => {
  const root = document.querySelector('#registro-conteudo.urbs-studio');
  if (!root) return;
  const form = root.querySelector('#report-form');
  const select = root.querySelector('#category');
  const choices = root.querySelector('#studio-categories');
  const coords = root.querySelector('#coordinates');
  const error = root.querySelector('#studio-category-error');
  const status = root.querySelector('#studio-location-state');
  const ready = root.querySelector('#studio-ready');
  const map = root.querySelector('#picker-map');
  const mapSection = root.querySelector('.studio-location');
  const expand = root.querySelector('#studio-expand');
  if (!form || !select || !choices || !coords || !map) return;
  const glyphs = {
    'Pavimentação': ['Pavimentação','M3 20 8 4h8l5 16M12 5v3m0 3v3m0 3v3'],
    'Iluminação pública': ['Iluminação','M8 21h8M12 21V7m0 0h5a3 3 0 0 0 0-6h-2a3 3 0 0 0-3 3v3m5-3v3'],
    'Acessibilidade': ['Acessibilidade','M12 3a2 2 0 1 0 0 4 2 2 0 0 0 0-4M4 9l8 2 8-2m-8 2v5m0 0-4 6m4-6 4 6'],
    'Descarte irregular de resíduos': ['Resíduos','M4 6h16M9 6V3h6v3M6 6l1 15h10l1-15M10 10v7m4-7v7'],
    'Drenagem': ['Drenagem','M12 3c-2 4-7 8-7 12a7 7 0 0 0 14 0c0-4-5-8-7-12M8 15a4 4 0 0 0 4 4'],
    'Sinalização': ['Sinalização','M12 3 2 20h20L12 3Zm0 6v5m0 3v.1'],
    'Outro': ['Outro','M5 12h.1m6.9 0h.1m6.9 0h.1']
  };
  function renderChoices() {
    choices.replaceChildren();
    for (const option of select.options) {
      if (!option.value) continue;
      const [label, path] = glyphs[option.value] || [option.textContent.trim(),glyphs.Outro[1]];
      const b = document.createElement('button'); b.type='button'; b.className='studio-choice'; b.dataset.value=option.value;
      b.setAttribute('aria-pressed','false');
      const svg=document.createElementNS('http://www.w3.org/2000/svg','svg');svg.setAttribute('viewBox','0 0 24 24');svg.setAttribute('aria-hidden','true');
      const line=document.createElementNS(svg.namespaceURI,'path');line.setAttribute('d',path);svg.append(line);
      const text=document.createElement('span');text.textContent=label;b.append(svg,text);
      b.addEventListener('click',()=>{select.value=option.value;select.dispatchEvent(new Event('change',{bubbles:true}));error.hidden=true;});
      choices.append(b);
    }
  }
  function sync() {
    for (const b of choices.children) b.setAttribute('aria-pressed',String(b.dataset.value===select.value));
    const located=Boolean(root.querySelector('#latitude').value && root.querySelector('#longitude').value);
    const complete=located && ['category','title','description'].every(id=>Boolean(root.querySelector('#'+id).value.trim()));
    const locationText=located?'Local definido':'Local ainda não definido';
    const readyText=complete?'Tudo pronto para salvar.':'Complete o registro para continuar.';
    if(status.textContent!==locationText) status.textContent=locationText;
    if(ready.textContent!==readyText) ready.textContent=readyText;
    status.classList.toggle('is-ready',located);ready.classList.toggle('is-ready',complete);
    if(select.value) error.hidden=true;
  }
  renderChoices();choices.hidden=false;select.classList.add('studio-native');select.tabIndex=-1;
  select.addEventListener('invalid',e=>{e.preventDefault();error.hidden=false;choices.querySelector('button')?.focus();});
  root.querySelector('#studio-category-label').addEventListener('click',e=>{e.preventDefault();(choices.querySelector('[aria-pressed=true]')||choices.querySelector('button'))?.focus();});
  new MutationObserver(()=>{renderChoices();sync();}).observe(select,{childList:true,subtree:true});
  new MutationObserver(sync).observe(coords,{childList:true,characterData:true,subtree:true,attributes:true,attributeFilter:['class']});
  form.addEventListener('input',sync);form.addEventListener('change',sync);window.addEventListener('pageshow',sync);
  // Existing async registration initialization may populate category without emitting a change event.
  let passes=0;const startup=window.setInterval(()=>{sync();if(++passes>=40)window.clearInterval(startup);},500);
  let resizeFrame=0;
  const refreshMap=()=>{cancelAnimationFrame(resizeFrame);resizeFrame=requestAnimationFrame(()=>window.dispatchEvent(new Event('resize')));};
  if(window.ResizeObserver)new ResizeObserver(refreshMap).observe(map);
  expand.addEventListener('click',()=>{const on=mapSection.classList.toggle('is-expanded');expand.setAttribute('aria-expanded',String(on));expand.lastChild.textContent=on?' Reduzir mapa':' Ampliar mapa';refreshMap();});
  sync();
});