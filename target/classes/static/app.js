(function(){
  const root = document.documentElement;
  const btn = document.querySelector('[data-theme-toggle]');
  const stored = localStorage.getItem('theme');

  function setTheme(theme){
    if(theme === 'light'){
      root.setAttribute('data-theme','light');
      localStorage.setItem('theme','light');
    }else{
      root.removeAttribute('data-theme');
      localStorage.setItem('theme','dark');
    }
  }

  if(stored === 'light') setTheme('light');

  if(btn){
    btn.addEventListener('click', ()=>{
      const nowLight = root.getAttribute('data-theme') === 'light';
      setTheme(nowLight ? 'dark' : 'light');
    });
  }

  // Smooth number count animation
  function animateNumber(el, to, duration){
    const from = 0;
    const start = performance.now();
    duration = duration || 900;

    function tick(now){
      const p = Math.min((now - start)/duration, 1);
      const val = from + (to - from) * (p*p*(3-2*p));
      el.textContent = val.toLocaleString(undefined,{maximumFractionDigits:2});
      if(p < 1) requestAnimationFrame(tick);
    }
    requestAnimationFrame(tick);
  }

  document.querySelectorAll('[data-animate-number]').forEach(el => {
    const to = Number(el.getAttribute('data-animate-number') || '0');
    const duration = Number(el.getAttribute('data-duration') || '900');
    animateNumber(el, to, duration);
  });
})();

