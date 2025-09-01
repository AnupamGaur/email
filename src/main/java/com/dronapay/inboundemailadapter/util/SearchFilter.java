package com.dronapay.inboundemailadapter.util;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.mail.Flags;
import jakarta.mail.search.AndTerm;
import jakarta.mail.search.FlagTerm;
import jakarta.mail.search.OrTerm;
import jakarta.mail.search.SearchTerm;
import jakarta.mail.search.SubjectTerm;


@Component
public class SearchFilter {
    @Value("#{'${email.subject.filter.list}'.split(';')}")
    private List<String> subjectFilterStrings;

    public SearchTerm getSearchTerm() {
        FlagTerm unseen = new FlagTerm(new Flags(Flags.Flag.SEEN), false);
        List<SubjectTerm> subjTermsList = new ArrayList<>();
        for(String subj : subjectFilterStrings) {
            SubjectTerm subjTerm = new SubjectTerm(subj);
            subjTermsList.add(subjTerm);
        }
        OrTerm orTermSubjs = new OrTerm(subjTermsList.toArray(new SubjectTerm[0]));
        AndTerm allTerm = new AndTerm(unseen, orTermSubjs);
        return allTerm;
    }

}
