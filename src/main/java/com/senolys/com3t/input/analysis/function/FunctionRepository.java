package com.senolys.com3t.input.analysis.function;

import java.util.ArrayList;
import java.util.List;

import com.senolys.com3t.input.analysis.function.view.*;

public class FunctionRepository {

    private FunctionRepository() {
    }

    public static Function buildFunction(String name, String data) {

        Function f = switch (name) {
            case PersonName.name -> new PersonName();
            case Translator.name -> new Translator();
            case Relator.name -> new Relator();
            case CustomText.name -> new CustomText();
            case PrefixText.name -> new PrefixText();
            case SuffixText.NAME -> new SuffixText();
            case KeepMainTerm.name -> new KeepMainTerm();
            case ISBNQualifier.name -> new ISBNQualifier();
            case ReplaceValueWithMap.name -> new ReplaceValueWithMap();
            default -> null;
        };

        if (f != null && data != null) {
            f.setData(data);
        }

        return f;
    }

    public static List<Function> getAllFunctions() {

        List<Function> fcts = new ArrayList<>();
        fcts.add(new PersonName());
        fcts.add(new Translator());
        fcts.add(new Relator());
        fcts.add(new CustomText());
        fcts.add(new PrefixText());
        fcts.add(new SuffixText());
        fcts.add(new KeepMainTerm());
        fcts.add(new ISBNQualifier());
        return fcts;
    }
}
