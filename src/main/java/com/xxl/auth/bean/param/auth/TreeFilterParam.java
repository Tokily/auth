package com.xxl.auth.bean.param.auth;

import com.xxl.auth.util.TreeFilter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TreeFilterParam implements TreeFilter {

    private Boolean enable;

    private Boolean display;

    @Override
    public String getId() {
        return null;
    }

    @Override
    public String getParentId() {
        return null;
    }

    @Override
    public void setChildren(List list) {

    }
}
