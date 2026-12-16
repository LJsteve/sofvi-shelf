import { mountSuspended } from '@nuxt/test-utils/runtime'
import { describe, expect, it } from 'vitest'
import App from '~/app.vue'

describe('app', () => {
  it('アプリ名を表示する', async () => {
    const wrapper = await mountSuspended(App)

    expect(wrapper.get('h1').text()).toBe('sofvi-shelf')
  })
})
