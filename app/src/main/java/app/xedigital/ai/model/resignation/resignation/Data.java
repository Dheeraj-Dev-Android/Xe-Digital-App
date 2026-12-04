package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Data {

    @SerializedName("next")
    private Object next;

    @SerializedName("departments")
    private List<DepartmentsItem> departments;

    @SerializedName("items")
    private List<ItemsItem> items;

    public Object getNext() {
        return next;
    }

    public void setNext(Object next) {
        this.next = next;
    }

    public List<DepartmentsItem> getDepartments() {
        return departments;
    }

    public void setDepartments(List<DepartmentsItem> departments) {
        this.departments = departments;
    }

    public List<ItemsItem> getItems() {
        return items;
    }

    public void setItems(List<ItemsItem> items) {
        this.items = items;
    }
}