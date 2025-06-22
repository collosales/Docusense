package com.doc.docusense.converters;

import com.doc.docusense.commons.Dept;

import java.util.*;
import java.util.stream.Collectors;

public class RequestBodyParser {
    // Empty constructor
    public RequestBodyParser(){
    }

    /**
     * Converts a string separated with semicolons into a list of strings.
     * @param userList A string containing values separated by semicolons
     * @return A list of strings which is split
     */
    public static List<String> convert(String userList) {
        return Arrays.stream(userList.split(";")).map(String::valueOf)
                .collect(Collectors.toList());
    }

    /**
     * Converts a string separated with semicolons of IDs into a list of Longs.
     * @param idList A string of numeric IDs separated by semicolons
     * @return A list of Long values which is parsed
     * @throws NumberFormatException if any value in the input is not valid long
     */
    public static List<Long> convertIds(String idList) {
        return Arrays.stream(idList.split(";")).map(Long::valueOf)
                .collect(Collectors.toList());
    }

    /**
     * Converts a string separated with semicolons into a list of departments
     * @param idList A string of department enum names separated by semicolons (e.g. "HR;LEGAL;IT")
     * @return A list of Department which is parsed
     * @throws IllegalArgumentException if any value does not match a valid Department
     */
    public static List<Dept> convertDepts(String idList) {
        return Arrays.stream(idList.split(";")).map(Dept::valueOf)
                .collect(Collectors.toList());
    }

}
