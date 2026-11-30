package de.aniondev.grafmon;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;
import java.util.Map;

import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.ServerStatus;

/**
 * Shows a configured grafana-instance together with the indicator of its {@link ServerStatus}.
 */
final class ServerStatusAdapter extends ArrayAdapter<GrafanaServer> {

    private final Map<String, ServerStatus> statuses;

    ServerStatusAdapter(Context context, List<GrafanaServer> servers, Map<String, ServerStatus> statuses) {
        super(context, R.layout.list_item_server, servers);
        this.statuses = statuses;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView == null ? LayoutInflater.from(getContext()).inflate(R.layout.list_item_server, parent, false) : convertView;
        GrafanaServer server = getItem(position);
        ServerStatus status = statuses.get(server.getId());
        ImageView indicator = view.findViewById(R.id.status_indicator);
        indicator.setImageResource(getIcon(status.getState()));
        indicator.setContentDescription(getContext().getString(getDescription(status.getState())));
        ((TextView) view.findViewById(R.id.server_label)).setText(server.getLabel());
        ((TextView) view.findViewById(R.id.server_username)).setText(server.getUsername());
        return view;
    }

    private static int getIcon(ServerStatus.State state) {
        switch (state) {
            case OK:
                return R.drawable.ic_status_ok;
            case LOGIN_FAILED:
                return R.drawable.ic_status_login_failed;
            case UNREACHABLE:
                return R.drawable.ic_status_unreachable;
            default:
                return R.drawable.ic_status_checking;
        }
    }

    private static int getDescription(ServerStatus.State state) {
        switch (state) {
            case OK:
                return R.string.status_ok;
            case LOGIN_FAILED:
                return R.string.status_login_failed;
            case UNREACHABLE:
                return R.string.status_unreachable;
            default:
                return R.string.status_checking;
        }
    }
}
