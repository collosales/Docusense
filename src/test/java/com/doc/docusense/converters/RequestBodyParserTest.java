package com.doc.docusense.converters;

import com.doc.docusense.commons.Dept;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class RequestBodyParserTest {

    RequestBodyParser rbp = new RequestBodyParser();
    @Test
    void convert() {
        String email1 = "a@a.com";
        String email2 = "b@a.com";
        String email3 = "cc@c@c.co.com.uk";
        List<String> emails = new ArrayList<>();
        emails.add(email1);
        emails.add(email2);
        emails.add(email3);
        String reqParam = email1 + ";" + email2 + ";" + email3;
        assertEquals(RequestBodyParser.convert(reqParam), emails);
    }

    @Test
    void convertIds() {
        Long Id1 = Long.valueOf(1337);
        Long Id2 = Long.valueOf(68);
        List<Long> Ids = new ArrayList<>();
        Ids.add(Id1);
        Ids.add(Id2);
        String reqParam = Id1 + ";" + Id2;
        assertEquals(RequestBodyParser.convertIds(reqParam), Ids);
    }

    @Test
    void convertDepts() {
        Dept d = Dept.LEGAL;
        Dept e = Dept.TECHNICAL;
        Dept p = Dept.FINANCIAL;
        List<Dept> depts = new ArrayList<Dept>();
        depts.add(d);
        depts.add(e);
        depts.add(p);
        String reqParam = d + ";" + e + ";" + p;
        assertEquals(RequestBodyParser.convertDepts(reqParam), depts);
    }
}