package model;

import java.util.LinkedList;
import java.util.List;

public class FAQSection {
    private final String topic;
    private final List<FAQItem> items;
    private FAQSection parent;
    private final List<FAQSection> subsections;

    public FAQSection(String topic) {
        this.topic = topic;
        this.items = new LinkedList<>();
        this.subsections = new LinkedList<>();
    }

    public void addSubsection(FAQSection section) {
        subsections.add(section);
        section.parent = this;
    }

    public void addItem(String question, String answer, String courseTag) {
        FAQItem item = new FAQItem(generateFAQId(), question, answer, courseTag);
        items.add(item);
    }

    public void addItem(String question, String answer) {
        FAQItem item = new FAQItem(generateFAQId(), question, answer);
        items.add(item);
    }

    public boolean removeItem(int id) {
        for (FAQItem item : items) {
            if (item.getId() == id) {
                items.remove(item);
                return true;
            }
        }
        return false;
    }

    public List<String> getItemsByTag(String courseCode) {
        List<String> matchingItems = new LinkedList<>();
        for (FAQItem item : items) {
            if (item.hasTag(courseCode)) {
                matchingItems.add("Question: " + item.getQuestion() + "\nAnswer: " + item.getAnswer());
            }
        }
        return matchingItems;
    }

    private int generateFAQId() {
       return items.isEmpty() ? 0 : items.get(items.size() - 1).getId() + 1;
    }
 
    public boolean hasTopic(String topic) {
        return this.topic.equals(topic);
    }

    public List<FAQSection> getSubsections() {
        return subsections;
    }

    public String getTopic() {
        return topic;
    }

    public List<FAQItem> getItems() {
        return items;
    }

    public FAQSection getParent() {
        return parent;
    }

    public void setParent(FAQSection parent) {
        this.parent = parent;
    }
}