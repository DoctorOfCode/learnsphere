package com.learnsphere.model;

import java.util.List;

/**
 * Contract for records that can be serialized into tabular CSV exports.
 */
public interface Exportable {

    List<String> getCsvHeaders();

    List<String> toCsvRow();
}
