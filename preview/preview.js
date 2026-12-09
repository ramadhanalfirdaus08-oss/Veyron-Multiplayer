(() => {
  const toast = document.querySelector('.toast');
  let timer;
  document.querySelectorAll('button').forEach((button) => {
    button.addEventListener('click', () => {
      toast.textContent = 'Preview visual saja — tombol tidak menjalankan fitur aplikasi.';
      toast.classList.add('visible');
      clearTimeout(timer);
      timer = setTimeout(() => toast.classList.remove('visible'), 2300);
    });
  });
})();
