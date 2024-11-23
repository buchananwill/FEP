package com.futuredyme.ServiceLayers.V2.Services.ui;

import com.futuredyme.Dto.mapping.UserGuideMarkdownMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.ui.UserGuideMarkdown;
import com.futuredyme.Entities.ui.UserGuideMarkdownDto;
import com.futuredyme.Entities.ui.UserGuideMarkdownRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class UserGuideMarkdownService extends AbstractBaseService<UserGuideMarkdown, UserGuideMarkdownDto> {
    private final UserGuideMarkdownMapper userGuideMarkdownMapper;
    private final UserGuideMarkdownRepository userGuideMarkdownRepository;

    public UserGuideMarkdownService(UserGuideMarkdownMapper userGuideMarkdownMapper,
                                    UserGuideMarkdownRepository userGuideMarkdownRepository) {
        super();
        this.userGuideMarkdownMapper = userGuideMarkdownMapper;
        this.userGuideMarkdownRepository = userGuideMarkdownRepository;
    }

    @Override
    protected Specification<UserGuideMarkdown> createSpecFromDto(UserGuideMarkdownDto userGuideMarkdownDto) {
        Specification<UserGuideMarkdown> level = SpecificationUtils.createSpecification(root -> root.get("level"), userGuideMarkdownDto.level());
        Specification<UserGuideMarkdown> htmlId = SpecificationUtils.createSpecification(root -> root.get("htmlId"), userGuideMarkdownDto.htmlId());
        return htmlId.and(level);
    }

    @Override
    protected Function<UserGuideMarkdownDto, UserGuideMarkdown> getEntityCreationFunction() {
        return userGuideMarkdownDto -> {
            UserGuideMarkdown userGuideMarkdown = new UserGuideMarkdown(userGuideMarkdownDto.htmlId());
            userGuideMarkdown.setBlockPosition(userGuideMarkdownDto.blockPosition());
            userGuideMarkdown.setLevel(userGuideMarkdownDto.level());
            userGuideMarkdown.setContent(userGuideMarkdownDto.content());
            return userGuideMarkdown;
        };
    }

    @Override
    protected PatchFromDto<UserGuideMarkdown, UserGuideMarkdownDto> getPatchingFunction() {
        return (userGuideMarkdown, userGuideMarkdownDto) -> {
            userGuideMarkdownMapper.partialUpdate(userGuideMarkdownDto, userGuideMarkdown);
            return userGuideMarkdown;
        };
    }

    @Override
    protected JpaRepository<UserGuideMarkdown, Long> getRepository() {
        return userGuideMarkdownRepository;
    }

    @Override
    protected JpaSpecificationExecutor<UserGuideMarkdown> getSpecificationExecutor() {
        return userGuideMarkdownRepository;
    }
}
