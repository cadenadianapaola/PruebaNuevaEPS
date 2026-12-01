import {
  EnvironmentProviders,
  Provider,
  inject,
  provideEnvironmentInitializer,
} from '@angular/core';
import { TranslateService, provideTranslateService } from '@ngx-translate/core';

import es from '../../../../public/assets/i18n/es.json';

/** Translation setup for tests: the real Spanish catalog, no HTTP loader. */
export function provideTestTranslations(): (Provider | EnvironmentProviders)[] {
  return [
    provideTranslateService({ lang: 'es', fallbackLang: 'es' }),
    provideEnvironmentInitializer(() => inject(TranslateService).setTranslation('es', es)),
  ];
}
