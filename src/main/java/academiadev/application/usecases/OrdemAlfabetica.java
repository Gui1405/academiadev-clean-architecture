package academiadev.application.usecases;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

final class OrdemAlfabetica {

    static final Comparator<String> PT_BR = Collator.getInstance(Locale.forLanguageTag("pt-BR"))::compare;

    private OrdemAlfabetica() {
    }
}
