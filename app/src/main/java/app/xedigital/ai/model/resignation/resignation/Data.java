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

    public List<DepartmentsItem> getDepartments() {
        return departments;
    }

    public List<ItemsItem> getItems() {
        return items;
    }
}
