const publicButton = document.querySelector('[data-menu-button]')
const publicMenu = document.querySelector('[data-menu]')
publicButton?.addEventListener('click', () => publicMenu?.classList.toggle('open'))

const sidebar = document.querySelector('.sidebar')
const overlay = document.querySelector('[data-sidebar-overlay]')
const openSidebar = () => {
  sidebar?.classList.add('open')
  overlay?.classList.add('open')
}
const closeSidebar = () => {
  sidebar?.classList.remove('open')
  overlay?.classList.remove('open')
}
document.querySelector('[data-sidebar-open]')?.addEventListener('click', openSidebar)
document.querySelector('[data-sidebar-close]')?.addEventListener('click', closeSidebar)
overlay?.addEventListener('click', closeSidebar)

document.querySelectorAll('form[data-confirm]').forEach((form) => {
  form.addEventListener('submit', (event) => {
    if (!window.confirm(form.dataset.confirm)) event.preventDefault()
  })
})
