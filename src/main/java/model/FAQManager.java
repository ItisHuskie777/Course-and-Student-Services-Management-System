package model;

import java.util.*;

import view.View;

import java.time.*;

public class FAQManager {

    private final List<FAQSection> sections;

    private final View view;

    public FAQManager(View view) {
        this.sections = new ArrayList<>();
        this.view = view;
    }

    // Initialize the FAQManager with a list of FAQSections
    public void initializeFromFAQ(FAQ faq) {
        if (faq != null) {
            sections.clear();
            sections.addAll(faq.getSections());
        }
    }

    public void addSection(String topic) {
        FAQSection newSection = new FAQSection(topic);
        sections.add(newSection);
        view.displaySuccess("Section '" + topic + "' added successfully.");
    }

    public void addSection(FAQSection faqSection) {
        if (!sections.contains(faqSection)) {
            sections.add(faqSection);
            faqSection.setParent(null);
        }
    }

    public void removeSection(FAQSection faqSection) {
        if (sections.contains(faqSection)) {
            promoteSubsections(faqSection);
            sections.remove(faqSection);
            view.displaySuccess("Section '" + faqSection.getTopic() + "' removed successfully.");
        } else {
            view.displayError("Section '" + faqSection.getTopic() + "' not found.");
        }
    }

    protected void promoteSubsections(FAQSection section) {
        if (section != null && !section.getSubsections().isEmpty()) {
            FAQSection parent = section.getParent();
            List<FAQSection> subsectionsToPromote = new ArrayList<>(section.getSubsections());
            
            for (FAQSection subsection : subsectionsToPromote) {
                if (parent != null) {
                    // If section has a parent, add subsections to that parent
                    parent.addSubsection(subsection);
                } else {
                    // If section is top-level, add subsections to top-level list
                    sections.add(subsection);
                    subsection.setParent(null);
                }
            }
        }
    }

    public List<FAQSection> getSections() {
        return sections;
    }

}
