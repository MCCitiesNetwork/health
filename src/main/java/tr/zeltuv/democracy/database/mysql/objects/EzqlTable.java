/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.database.mysql.objects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import tr.zeltuv.democracy.database.mysql.exception.EzqlColumnOrderException;
import tr.zeltuv.democracy.database.mysql.objects.EzqlColumn;
import tr.zeltuv.democracy.database.mysql.objects.EzqlDatabase;
import tr.zeltuv.democracy.database.mysql.objects.EzqlRow;

public class EzqlTable {
    private String name;
    private EzqlDatabase database;
    private List<EzqlColumn> columns = new ArrayList<EzqlColumn>();

    protected EzqlTable(String name, EzqlDatabase database, EzqlColumn ... ezqlColumn) {
        this.name = name;
        this.database = database;
        this.columns.addAll(Arrays.asList(ezqlColumn));
    }

    public List<EzqlColumn> getColumns() {
        return this.columns;
    }

    public EzqlColumn getColumn(String name) {
        return this.columns.stream().filter(column -> column.getName().equalsIgnoreCase(name)).findAny().orElse(null);
    }

    public String getName() {
        return this.name;
    }

    public void pushRow(Object ... values) {
        if (values.length != this.columns.size()) {
            throw new EzqlColumnOrderException(values.length, this.columns.size());
        }
        this.database.getEzqlQuery().addRow(this, values);
    }

    public LinkedList<EzqlRow> getAllRows(Set<String> neededColumns) {
        return this.database.getEzqlQuery().getAllRows(this, neededColumns);
    }

    public LinkedList<EzqlRow> getAllRows() {
        return this.database.getEzqlQuery().getAllRows(this, this.getColumnsName());
    }

    public Set<String> getColumnsName() {
        return this.columns.stream().map(EzqlColumn::getName).collect(Collectors.toSet());
    }

    public List<EzqlRow> getRows(String where, String whereValue) {
        return this.getRows(where, whereValue, this.getColumnsName());
    }

    public EzqlRow getSingleRow(String where, String whereValue) {
        return this.getSingleRow(where, whereValue, this.getColumnsName());
    }

    public List<EzqlRow> getRows(String where, String whereValue, Set<String> neededColumns) {
        return this.database.getEzqlQuery().getRows(this, where, whereValue, neededColumns);
    }

    public EzqlRow getSingleRow(String where, String whereValue, Set<String> neededColumns) {
        return this.database.getEzqlQuery().getSingleRow(this, where, whereValue, neededColumns);
    }

    public Object getSingleValue(String requestedValue, String where, String whereValue) {
        EzqlRow ezqlRow = this.getSingleRow(where, whereValue, Set.of(requestedValue));
        return ezqlRow.getValue(requestedValue);
    }

    public void removeRows(String where, Object whereValue) {
        this.database.getEzqlQuery().remove(this, where, whereValue);
    }

    public void updateRow(String where, String whereValue, EzqlRow ezqlRow) {
        this.database.getEzqlQuery().update(this, where, whereValue, ezqlRow);
    }

    protected EzqlDatabase getDatabase() {
        return this.database;
    }
}

