import { expect, type Page, test } from '@playwright/test'

/** Wykonuje jedną dostępną decyzję gracza; zwraca false, gdy rozdanie się skończyło. */
async function humanStep(page: Page): Promise<boolean> {
  const button = (name: string | RegExp) => page.getByRole('button', { name })
  if (await button('Rozdaj następne').isVisible()) return false
  if (await button(/^Licytuj \d+$/).isVisible()) {
    await button(/^Licytuj \d+$/).click()
  } else if (await button('Weź musik 1').isVisible()) {
    await button('Weź musik 1').click()
  } else if (await button('Odłóż wybrane karty').isVisible()) {
    const cards = page.locator('.hand .card--playable')
    await cards.nth(0).click()
    await cards.nth(1).click()
    await button('Odłóż wybrane karty').click()
  } else if (await button(/^Graj \d+$/).isVisible()) {
    await button(/^Graj \d+$/).click()
  } else if ((await page.locator('.hand .card--playable').count()) > 0) {
    await page.locator('.hand .card--playable').first().click()
  }
  await page.waitForTimeout(100)
  return true
}

test('gracz rozgrywa pełne rozdanie z przeciwnikiem AI', async ({ page }) => {
  await page.goto('/')
  // nowe konto: nick + hasło
  await page.getByRole('tab', { name: 'Załóż konto' }).click()
  await page.getByLabel('Nick').fill(`E2E${Date.now() % 100000}`)
  await page.getByLabel('Hasło', { exact: true }).fill('tajne123')
  await page.getByLabel('Powtórz hasło').fill('tajne123')
  await page.getByRole('button', { name: 'Załóż konto' }).last().click()
  await page.getByRole('button', { name: 'Nowa partia' }).click()

  await expect(page.getByRole('region', { name: 'Stół' })).toBeVisible()
  await expect(page.getByRole('region', { name: 'Przeciwnik' }).getByText('AI')).toBeVisible()

  for (let i = 0; i < 80 && (await humanStep(page)); i++) {
    // gramy, aż pojawi się rozliczenie rozdania
  }

  await expect(page.getByRole('button', { name: 'Rozdaj następne' })).toBeVisible()
  await expect(page.getByRole('heading', { name: /ugrywa/i })).toBeVisible()

  // tabela wyników i lewy są w nakładce
  const tools = page.getByRole('navigation', { name: 'Panel gry' })
  await tools.getByRole('button', { name: 'Wyniki' }).click()
  await expect(page.getByRole('table', { name: 'Do tysiąca' }).getByRole('row')).toHaveCount(3)
  await page.getByRole('tab', { name: 'Lewy' }).click()
  await expect(page.getByRole('list', { name: 'Lewy w rozdaniu' }).getByRole('listitem')).toHaveCount(10)
  await page.keyboard.press('Escape')
  await expect(page.getByRole('dialog', { name: 'Panel gry' })).toBeHidden()
})

test('gość gra i widzi swoje statystyki', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('button', { name: 'Graj jako gość' }).click()
  await expect(page.getByText(/^Gość-\d{4}$/)).toBeVisible()
  await page.getByRole('button', { name: 'Nowa partia' }).click()
  await expect(page.getByRole('region', { name: 'Stół' })).toBeVisible()

  await page.getByRole('button', { name: 'Statystyki' }).click()
  await expect(page.getByRole('heading', { name: 'Statystyki' })).toBeVisible()
  await expect(page.getByRole('cell', { name: 'w toku' })).toBeVisible()
})
