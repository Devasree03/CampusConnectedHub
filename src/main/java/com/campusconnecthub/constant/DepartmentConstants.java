package com.campusconnecthub.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DepartmentConstants {

    public static final List<String> SUPPORTED_DEPARTMENTS = Collections.unmodifiableList(
            Arrays.asList("CSE", "IT", "ECE", "EEE", "MECH", "CIVIL", "AI&DS")
    );

    private DepartmentConstants() {}
}
