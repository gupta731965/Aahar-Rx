package com.aaharrx.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.aaharrx.app.databinding.DialogResultBottomSheetBinding;
import com.aaharrx.app.model.InteractionResponse;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.gson.Gson;

/**
 * Material BottomSheet Dialog rendering drug-diet interaction results dynamically
 * based on the determined clinical risk severity (CRITICAL, MODERATE, SAFE).
 */
public class ResultBottomSheetDialog extends BottomSheetDialogFragment {

    public static final String TAG = "ResultBottomSheetDialog";
    private static final String ARG_RESPONSE_JSON = "arg_response_json";

    private DialogResultBottomSheetBinding binding;
    private Runnable onDismissListener;

    public static ResultBottomSheetDialog newInstance(InteractionResponse response) {
        ResultBottomSheetDialog dialog = new ResultBottomSheetDialog();
        Bundle args = new Bundle();
        args.putString(ARG_RESPONSE_JSON, new Gson().toJson(response));
        dialog.setArguments(args);
        return dialog;
    }

    public void setOnDismissListener(Runnable listener) {
        this.onDismissListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogResultBottomSheetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() == null) return;
        String json = getArguments().getString(ARG_RESPONSE_JSON);
        if (json == null || json.isEmpty()) return;

        InteractionResponse response = new Gson().fromJson(json, InteractionResponse.class);
        if (response != null) {
            renderDynamicRiskUI(response);
        }

        binding.btnDismiss.setOnClickListener(v -> {
            dismiss();
            if (onDismissListener != null) {
                onDismissListener.run();
            }
        });
    }

    /**
     * Dynamically renders the theme and severity badges:
     * - CRITICAL -> Red background #D32F2F, Warning Icon, High-priority alert banner
     * - MODERATE -> Amber background #FFA000, Caution Icon
     * - SAFE     -> Green background #388E3C, Verified Icon
     */
    private void renderDynamicRiskUI(InteractionResponse response) {
        String riskLevel = response.getRiskLevel() != null ? response.getRiskLevel().toUpperCase() : "SAFE";

        int bannerBgRes;
        int iconRes;
        int bannerColor;
        int tintCardBgColor;
        int tintCardBorderColor;
        String riskTitle;
        String riskSubtitle;

        switch (riskLevel) {
            case "CRITICAL":
                bannerBgRes = R.drawable.badge_critical;
                iconRes = R.drawable.ic_warning;
                bannerColor = ContextCompat.getColor(requireContext(), R.color.risk_critical);
                tintCardBgColor = ContextCompat.getColor(requireContext(), R.color.risk_critical_bg);
                tintCardBorderColor = ContextCompat.getColor(requireContext(), R.color.risk_critical_border);
                riskTitle = getString(R.string.risk_critical);
                riskSubtitle = getString(R.string.risk_critical_alert);
                break;

            case "MODERATE":
                bannerBgRes = R.drawable.badge_moderate;
                iconRes = R.drawable.ic_caution;
                bannerColor = ContextCompat.getColor(requireContext(), R.color.risk_moderate);
                tintCardBgColor = ContextCompat.getColor(requireContext(), R.color.risk_moderate_bg);
                tintCardBorderColor = ContextCompat.getColor(requireContext(), R.color.risk_moderate_border);
                riskTitle = getString(R.string.risk_moderate);
                riskSubtitle = getString(R.string.risk_moderate_alert);
                break;

            case "SAFE":
            default:
                bannerBgRes = R.drawable.badge_safe;
                iconRes = R.drawable.ic_verified;
                bannerColor = ContextCompat.getColor(requireContext(), R.color.risk_safe);
                tintCardBgColor = ContextCompat.getColor(requireContext(), R.color.risk_safe_bg);
                tintCardBorderColor = ContextCompat.getColor(requireContext(), R.color.risk_safe_border);
                riskTitle = getString(R.string.risk_safe);
                riskSubtitle = getString(R.string.risk_safe_alert);
                break;
        }

        // Apply Banner Styles
        binding.riskBannerLayout.setBackgroundResource(bannerBgRes);
        binding.ivRiskIcon.setImageResource(iconRes);
        binding.tvRiskLevelBadge.setText(riskTitle);
        binding.tvRiskAlertSubtitle.setText(riskSubtitle);

        // Apply Content Texts
        binding.tvHeadline.setText(response.getLocalizedHeadline());
        binding.tvDetectedFood.setText(response.getDetectedFood());
        binding.tvDetectedDrug.setText(response.getDetectedDrug());
        binding.tvClinicalExplanation.setText(response.getClinicalExplanation());
        binding.tvDietaryAction.setText(response.getDietaryAction());

        // Tint Dietary Action Card
        binding.cardDietaryAction.setCardBackgroundColor(tintCardBgColor);
        binding.cardDietaryAction.setStrokeColor(tintCardBorderColor);
        binding.tvDietaryAction.setTextColor(bannerColor);

        // Populate Scientific References
        populateReferences(response);
    }

    private void populateReferences(InteractionResponse response) {
        binding.referencesContainer.removeAllViews();
        if (response.getScientificReferences() == null || response.getScientificReferences().isEmpty()) {
            binding.tvReferencesHeader.setVisibility(View.GONE);
            binding.referencesContainer.setVisibility(View.GONE);
            return;
        }

        binding.tvReferencesHeader.setVisibility(View.VISIBLE);
        binding.referencesContainer.setVisibility(View.VISIBLE);

        for (int i = 0; i < response.getScientificReferences().size(); i++) {
            String ref = response.getScientificReferences().get(i);
            TextView tvRef = new TextView(requireContext());
            tvRef.setText(String.format("• %s", ref));
            tvRef.setTextSize(12);
            tvRef.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
            tvRef.setPadding(0, 4, 0, 4);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 2, 0, 2);
            tvRef.setLayoutParams(params);

            binding.referencesContainer.addView(tvRef);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
