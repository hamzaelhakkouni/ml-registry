
package com.inpt.mlregistry.service;

import com.inpt.mlregistry.dao.ModelDAO;
import com.inpt.mlregistry.dao.UserDAO;
import com.inpt.mlregistry.dto.ModelCreateDTO;
import com.inpt.mlregistry.dto.ModelFullDTO;
import com.inpt.mlregistry.dto.ModelPreviewDTO;
import com.inpt.mlregistry.dto.UserPreview;
import com.inpt.mlregistry.model.Model;
import com.inpt.mlregistry.model.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModelService {

    private final ModelDAO modelDao;
    private final UserDAO userDao;

    public ModelService(ModelDAO modelDao, UserDAO userDao) {
        this.modelDao = modelDao;
        this.userDao = userDao;
    }

    private UserPreview convertUser(User user) {
        UserPreview preview = new UserPreview();
        preview.setId(user.getId());
        preview.setTitle(user.getTitle());
        preview.setFirstName(user.getFirstName());
        preview.setLastName(user.getLastName());
        preview.setPicture(user.getPicture());
        return preview;
    }

    private ModelPreviewDTO convertToPreview(Model model) {
        ModelPreviewDTO dto = new ModelPreviewDTO();
        dto.setId(model.getId());
        dto.setName(model.getName());

        String description = model.getDescription();
        if (description != null && description.length() > 50) {
            description = description.substring(0, 50);
        }

        dto.setDescription(description);
        dto.setFramework(model.getFramework());
        dto.setVersion(model.getVersion());
        dto.setDownloads(model.getDownloads());
        dto.setTags(model.getTags());
        dto.setPublishDate(model.getPublishDate());
        dto.setOwner(convertUser(model.getOwner()));

        return dto;
    }

    private ModelFullDTO convertToFull(Model model) {
        ModelFullDTO dto = new ModelFullDTO();
        dto.setId(model.getId());
        dto.setName(model.getName());
        dto.setDescription(model.getDescription());
        dto.setFramework(model.getFramework());
        dto.setVersion(model.getVersion());
        dto.setArtifactUrl(model.getArtifactUrl());
        dto.setDownloads(model.getDownloads());
        dto.setTags(model.getTags());
        dto.setPublishDate(model.getPublishDate());
        dto.setOwner(convertUser(model.getOwner()));
        return dto;
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> getAllModels(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "publishDate")
        );

        Page<Model> models = modelDao.findAll(pageable);
        return models.map(this::convertToPreview);
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> findByUserId(String id, int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "publishDate")
        );

        Page<Model> models = modelDao.findByOwner_Id(id, pageable);
        return models.map(this::convertToPreview);
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> findModelByTag(String tag, int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "publishDate")
        );

        Page<Model> models = modelDao.findByTagsContaining(tag, pageable);
        return models.map(this::convertToPreview);
    }

    @Transactional(readOnly = true)
    public ModelFullDTO findModelById(String id) {
        Model model = modelDao.findById(id).orElse(null);

        if (model == null) {
            return null;
        }

        return convertToFull(model);
    }

    public ModelFullDTO createModel(ModelCreateDTO m) throws Exception {
        if (m == null) {
            throw new Exception("Les données du modèle sont obligatoires");
        }

        Model model = new Model();

        if (m.getOwnerId() != null &&
                m.getName() != null &&
                m.getFramework() != null &&
                m.getVersion() != null) {

            User owner = userDao.findById(m.getOwnerId()).orElse(null);

            if (owner == null) {
                throw new Exception("Utilisateur introuvable !");
            }

            model.setName(m.getName());
            model.setDescription(m.getDescription());
            model.setFramework(m.getFramework());
            model.setVersion(m.getVersion());
            model.setTags(m.getTags());
            model.setOwner(owner);
            model.setArtifactUrl(m.getArtifactUrl());

        } else {
            throw new Exception("Les éléments nécessaire pour créer un model n'existe pas !");
        }

        Model savedModel = modelDao.save(model);
        return convertToFull(savedModel);
    }

    public ModelFullDTO updateModelById(ModelCreateDTO m, String id) {
        if (m == null) {
            return null;
        }

        Model model = modelDao.findById(id).orElse(null);

        if (model == null) {
            return null;
        }

        model.setName(m.getName());
        model.setDescription(m.getDescription());
        model.setFramework(m.getFramework());
        model.setVersion(m.getVersion());
        model.setTags(m.getTags());
        model.setArtifactUrl(m.getArtifactUrl());

        Model updatedModel = modelDao.save(model);
        return convertToFull(updatedModel);
    }

    public String deleteModel(String id) {
        modelDao.deleteById(id);
        return id;
    }
}
