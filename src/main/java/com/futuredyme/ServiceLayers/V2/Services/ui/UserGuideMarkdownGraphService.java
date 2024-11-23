package com.futuredyme.ServiceLayers.V2.Services.ui;

import com.futuredyme.Entities.ui.UserGuideMarkdown;
import com.futuredyme.Entities.ui.UserGuideMarkdownClosure;
import com.futuredyme.Entities.ui.UserGuideMarkdownClosureRepository;
import com.futuredyme.Entities.ui.UserGuideMarkdownDto;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class UserGuideMarkdownGraphService extends AbstractGraphService<UserGuideMarkdown, UserGuideMarkdownDto, UserGuideMarkdownClosure> {
    private final GenericClosureService<UserGuideMarkdown, UserGuideMarkdownClosure> genericClosureService;
    private final UserGuideMarkdownService userGuideMarkdownService;
    private final UserGuideMarkdownBatchService userGuideMarkdownBatchService;
    private final UserGuideMarkdownClosureRepository userGuideMarkdownClosureRepository;

    public UserGuideMarkdownGraphService(GenericClosureService<UserGuideMarkdown, UserGuideMarkdownClosure> genericClosureService, UserGuideMarkdownService userGuideMarkdownService, UserGuideMarkdownBatchService userGuideMarkdownBatchService,
                                         UserGuideMarkdownClosureRepository userGuideMarkdownClosureRepository) {
        super();
        this.genericClosureService = genericClosureService;
        this.userGuideMarkdownService = userGuideMarkdownService;
        this.userGuideMarkdownBatchService = userGuideMarkdownBatchService;
        this.userGuideMarkdownClosureRepository = userGuideMarkdownClosureRepository;
    }

    @Override
    protected Class<UserGuideMarkdown> getEntityClass() {
        return UserGuideMarkdown.class;
    }

    @Override
    protected Class<UserGuideMarkdownClosure> getEntityClosureClass() {
        return UserGuideMarkdownClosure.class;
    }

    @Override
    protected GenericClosureService<UserGuideMarkdown, UserGuideMarkdownClosure> getGenericClosureService() {
        return genericClosureService;
    }

    @Override
    protected AbstractBaseService<UserGuideMarkdown, UserGuideMarkdownDto> getBaseService() {
        return userGuideMarkdownService;
    }

    @Override
    protected AbstractBatchService<UserGuideMarkdown, UserGuideMarkdownDto> getBatchingService() {
        return userGuideMarkdownBatchService;
    }

    @Override
    protected JpaRepository<UserGuideMarkdownClosure, Long> getClosureRepository() {
        return userGuideMarkdownClosureRepository;
    }
}
