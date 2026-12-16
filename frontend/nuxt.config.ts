// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  compatibilityDate: '2026-12-16',
  modules: ['@nuxt/eslint', '@pinia/nuxt'],
  devtools: { enabled: true },
  typescript: { strict: true },
})
