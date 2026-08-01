import { useI18n } from 'vue-i18n'
import { termTranslations } from '../i18n/terms'
import {
  statusTranslations,
  bcTypeNameTranslations,
  purposeTranslations,
  yesNoTranslations,
} from '../i18n'

export function useUiI18n() {
  const { t, locale } = useI18n()

  const humanize = (key) => {
    if (typeof key !== 'string') return key
    const spaced = key.replace(/([A-Z])/g, ' $1').trim()
    return spaced.charAt(0).toUpperCase() + spaced.slice(1)
  }

  function tr(value) {
    if (value === null || value === undefined) return value
    return termTranslations[locale.value]?.[value] ?? humanize(value)
  }

  function trStatus(value) {
    if (!value) return value
    return statusTranslations[value]?.[locale.value] ?? value
  }

  function trBcTypeName(code) {
    if (!code) return code
    const key = `bc_${code}`
    return bcTypeNameTranslations[key]?.[locale.value] ?? code
  }

  function trPurpose(value) {
    if (!value) return value
    return purposeTranslations[value]?.[locale.value] ?? value
  }

  function trYesNo(value) {
    if (!value) return value
    return yesNoTranslations[value]?.[locale.value] ?? value
  }

  function setLocale(value) {
    locale.value = value
    localStorage.setItem('bc-notice-locale', value)
    document.documentElement.lang = value
  }

  return {
    t,
    tr,
    trStatus,
    trBcTypeName,
    trPurpose,
    trYesNo,
    locale,
    setLocale,
  }
}
