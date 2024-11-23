package com.futuredyme.ServiceLayers.V2.Services.ui;

import com.futuredyme.Entities.ui.UserGuideMarkdown;
import com.futuredyme.Entities.ui.UserGuideMarkdownDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class UserGuideMarkdownBatchService extends AbstractBatchService<UserGuideMarkdown, UserGuideMarkdownDto> {
    private final UserGuideMarkdownService userGuideMarkdownService;

    public UserGuideMarkdownBatchService(UserGuideMarkdownService userGuideMarkdownService) {
        super();
        this.userGuideMarkdownService = userGuideMarkdownService;
    }

    @Override
    protected AbstractBaseService<UserGuideMarkdown, UserGuideMarkdownDto> getAbstractBaseService() {
        return userGuideMarkdownService;
    }
}
