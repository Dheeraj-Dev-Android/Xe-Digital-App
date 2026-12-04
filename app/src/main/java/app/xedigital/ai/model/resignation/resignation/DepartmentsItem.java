package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

public class DepartmentsItem {

    @SerializedName("name")
    private String name;

    @SerializedName("_id")
    private String id;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}