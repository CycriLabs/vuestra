package com.cycrilabs.vuestra.persons.core.dashboards.control;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.dashboards.boundary.DashboardsService;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateDashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.CreateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.DashboardDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.InvalidWidgetException;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.UpdateWidgetDTO;
import com.cycrilabs.vuestra.persons.api.dashboards.entity.WidgetDTO;
import com.cycrilabs.vuestra.persons.core.dashboards.boundary.DashboardsRepository;
import com.cycrilabs.vuestra.persons.core.dashboards.boundary.WidgetsRepository;
import com.cycrilabs.vuestra.persons.core.dashboards.entity.Dashboard;
import com.cycrilabs.vuestra.persons.core.dashboards.entity.Widget;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@RequestScoped
@Transactional
public class DashboardsServiceImpl implements DashboardsService {
    private final DashboardMapper dashboardMapper;
    private final WidgetMapper widgetMapper;
    private final DashboardsRepository dashboardsRepository;
    private final WidgetsRepository widgetsRepository;

    @Override
    public DashboardDTO createDashboard(final CreateDashboardDTO dto) {
        if (dto.getWidgets() != null) {
            final List<CreateWidgetDTO> widgets = dto.getWidgets();
            rejectProblems(IntStream.range(0, widgets.size())
                    .mapToObj(i -> WidgetConfigs.validate(widgets.get(i).getConfig(),
                            widgets.get(i).getType(), "widgets[" + i + "].config")));
        }

        final Dashboard entity = dashboardMapper.fromDTO(dto);

        if (entity.getWidgets() != null) {
            for (final Widget widget : entity.getWidgets()) {
                widget.setDashboard(entity);
                widget.setCreator(entity.getCreator());
            }
        }

        dashboardsRepository.persist(entity);
        return dashboardMapper.toDTO(entity);
    }

    @Override
    public ListDTO<DashboardDTO> readDashboards() {
        final List<DashboardDTO> entities = dashboardsRepository.findByUser()
                .stream()
                .map(dashboardMapper::toDTO)
                .toList();
        return new ListDTO<>(entities, Long.valueOf(entities.size()));
    }

    @Override
    public DashboardDTO readDashboard(final UUID id) throws DataNotFoundException {
        final Dashboard dashboard = dashboardsRepository.readById(id);
        return dashboardMapper.toDTO(dashboard);
    }

    @Override
    public void deleteDashboard(final UUID id) throws DataNotFoundException {
        final Dashboard dashboard = dashboardsRepository.readById(id);
        dashboardsRepository.remove(dashboard);
    }

    @Override
    public WidgetDTO createWidget(final UUID dashboardId, final CreateWidgetDTO dto)
            throws DataNotFoundException {
        final Dashboard dashboard = dashboardsRepository.readById(dashboardId);
        rejectProblems(Stream.of(
                WidgetConfigs.validate(dto.getConfig(), dto.getType(), "config")));
        final Widget widget = widgetMapper.fromDTO(dto);
        widget.setDashboard(dashboard);
        widgetsRepository.persist(widget);
        return widgetMapper.toDTO(widget);
    }

    @Override
    public void updateWidgets(final UUID dashboardId, final List<UpdateWidgetDTO> widgets)
            throws DataNotFoundException {
        final Dashboard dashboard = dashboardsRepository.readById(dashboardId);
        rejectProblems(IntStream.range(0, widgets.size())
                .mapToObj(i -> WidgetConfigs.validate(widgets.get(i).getConfig(),
                        widgets.get(i).getType(), "[" + i + "].config")));
        final Map<UUID, Widget> existingWidgets = dashboard.getWidgets()
                .stream()
                .collect(Collectors.toMap(Widget::getId, Function.identity()));
        for (final UpdateWidgetDTO widget : widgets) {
            final Widget existingWidget = existingWidgets.get(widget.getId());
            // Widget not found in current list, add a new one to the dashboard
            if (existingWidget == null) {
                final Widget newWidget = widgetMapper.fromDTO(widget);
                newWidget.setDashboard(dashboard);
                dashboard.getWidgets().add(newWidget);
                continue;
            }

            // Widget found, update it
            widgetMapper.patchDTO(widget, existingWidget);
        }

        // Remove widgets that are not in the updated list
        final List<UUID> updatedWidgetIds = widgets.stream()
                .map(UpdateWidgetDTO::getId)
                .toList();
        final List<Widget> widgetsToRemove = dashboard.getWidgets()
                .stream()
                .filter(w -> !updatedWidgetIds.contains(w.getId()))
                .toList();
        for (final Widget widgetToRemove : widgetsToRemove) {
            dashboard.getWidgets().remove(widgetToRemove);
        }
    }

    @Override
    public void updateWidget(final UUID dashboardId, final UUID widgetId,
            final UpdateWidgetDTO dto) throws DataNotFoundException {
        final Dashboard dashboard = dashboardsRepository.readById(dashboardId);
        final Widget widget = widgetsRepository.readById(widgetId);

        // Verify widget belongs to dashboard
        if (!widget.getDashboard().getId().equals(dashboard.getId())) {
            throw new DataNotFoundException("Widget does not belong to the specified dashboard");
        }

        rejectProblems(Stream.of(
                WidgetConfigs.validate(dto.getConfig(), dto.getType(), "config")));
        widgetMapper.patchDTO(dto, widget);
        widgetsRepository.merge(widget);
    }

    @Override
    public void deleteWidget(final UUID dashboardId, final UUID widgetId)
            throws DataNotFoundException {
        final Dashboard dashboard = dashboardsRepository.readById(dashboardId);
        final Widget widget = widgetsRepository.readById(widgetId);

        // Verify widget belongs to dashboard
        if (!widget.getDashboard().getId().equals(dashboard.getId())) {
            throw new DataNotFoundException("Widget does not belong to the specified dashboard");
        }

        widgetsRepository.remove(widget);
    }

    private static void rejectProblems(final Stream<Optional<APIErrorDetailDTO>> problems) {
        final List<APIErrorDetailDTO> details = problems.flatMap(Optional::stream).toList();
        if (!details.isEmpty()) {
            throw new InvalidWidgetException(details);
        }
    }
}
