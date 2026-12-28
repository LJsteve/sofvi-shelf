// @ts-check
import eslintConfigPrettier from 'eslint-config-prettier'
import withNuxt from './.nuxt/eslint.config.mjs'

// 整形は Prettier に任せ、ESLint の整形ルールは無効にする
export default withNuxt(
  // openapi.yaml からの自動生成ファイルは対象外
  { ignores: ['app/types/api.d.ts'] },
  eslintConfigPrettier,
)
