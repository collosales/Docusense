package com.doc.docusense.converters;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class RequestBodyParser {
    public RequestBodyParser(){

    }

    public static List<String> convert(String userList) {
        return Arrays.stream(userList.split(";")).map(String::valueOf)
                .collect(Collectors.toList());
    }

    public static List<Long> convertIds(String idList) {
        return Arrays.stream(idList.split(";")).map(Long::valueOf)
                .collect(Collectors.toList());
    }

}
