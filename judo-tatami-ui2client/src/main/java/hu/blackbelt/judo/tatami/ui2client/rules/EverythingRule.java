package hu.blackbelt.judo.tatami.ui2client.rules;

import java.util.List;

public class EverythingRule extends Rule {
    EverythingRule(List<Part> syntax, String definition) {
        super(syntax, definition);
    }

    @Override
    public Boolean matches(String relativePath) {
        return true;
    }

    @Override
    protected Operation getExcludeOperation(){ return Operation.EXCLUDE_AND_TERMINATE; }
}
