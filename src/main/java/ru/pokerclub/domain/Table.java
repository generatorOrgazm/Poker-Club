
package ru.pokerclub.domain;

import ru.pokerclub.domain.enums.TableStatus;

public class Table {

    private Long id;
    private int number;
    private int capacity;
    private TableStatus status;

    public Table(int number, int capacity) {
        this.number = number;
        this.capacity = capacity;
        this.status = TableStatus.AVAILABLE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public int getCapacity() {
        return capacity;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }
}
