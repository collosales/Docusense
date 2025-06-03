package com.doc.docusense.converters;

import com.doc.docusense.commons.Dept;

import java.util.*;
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

    public static List<Dept> convertDepts(String idList) {
        return Arrays.stream(idList.split(";")).map(Dept::valueOf)
                .collect(Collectors.toList());
    }

    public static List<String> convertCustomWorkflowByEmail(String params){
        List<String> ret = new ArrayList<>();
        String[] collector = params.split(":");
        ret.add(collector[0]);
        ret.addAll(List.of(collector[1].split(";")));
        return ret;
    }

    public static List<Object> convertCustomWorkflowByDept(String params){
        List<Object> ret = new ArrayList<>();
        String[] collector = params.split(":");
        ret.add(collector[0]);
        ret.addAll(Arrays.stream(collector[1].split(";")).map(Dept::valueOf)
                .collect(Collectors.toList()));
        return ret;
    }

    public static Map<String, List<String>> convertCustomWorkflow(String param){
        Map<String, List<String>> wmap = new HashMap<>();
        List<String> all = Arrays.stream(param.split("\n")).map(String::valueOf)
                .collect(Collectors.toList());
        for(String l : all){
            String[] collector = l.split(":");
            List<String> signatories = List.of(collector[1].split(";"));
            wmap.put(collector[0], signatories);
        }
        return wmap;
    }

}
