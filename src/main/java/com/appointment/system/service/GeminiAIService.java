package com.appointment.system.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GeminiAIService {
    
    public Map<String, Object> suggestBestTime(List<String> busyTimes, Map<String, String> workingHours,
                                              String serviceType, Integer duration) {
        
        System.out.println("🤖 Gemini AI Service: Working in OFFLINE mode");
        
        if (busyTimes == null) {
            busyTimes = Collections.emptyList();
        }
        
        String startHour = "08:00";
        String endHour = "17:00";
        
        if (workingHours != null) {
            startHour = workingHours.getOrDefault("start", "08:00");
            endHour = workingHours.getOrDefault("end", "17:00");
        }
        
        List<Map<String, String>> suggestions = new ArrayList<>();
        
        String[] defaultTimes = {"09:00", "10:00", "11:00", "14:00", "15:00", "16:00"};
        
        LocalDateTime startDate = LocalDateTime.now().plusDays(1).withHour(0).withMinute(0);
        
        for (int day = 0; day < 7; day++) { 
            LocalDateTime currentDate = startDate.plusDays(day);
            String dayName = getArabicDayName(currentDate.getDayOfWeek().getValue());
            
            if (dayName.equals("الجمعة")) {
                continue;
            }
            
            for (String time : defaultTimes) {
                try {
                    LocalDateTime suggestedDateTime = currentDate
                        .withHour(Integer.parseInt(time.split(":")[0]))
                        .withMinute(Integer.parseInt(time.split(":")[1]));
                    
                    if (isWithinWorkingHours(suggestedDateTime.toLocalTime(), startHour, endHour)) {
                        
                        if (!isTimeBusy(suggestedDateTime, busyTimes)) {
                            
                            Map<String, String> suggestion = new HashMap<>();
                            suggestion.put("day", dayName);
                            suggestion.put("date", suggestedDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                            suggestion.put("time", time);
                            suggestion.put("fullDateTime", suggestedDateTime.format(DateTimeFormatter.ISO_DATE_TIME));
                            suggestion.put("reason", "وقت مناسب ومتاح");
                            suggestion.put("confidence", "عالية");
                            suggestion.put("duration", duration + " دقيقة");
                            
                            suggestions.add(suggestion);
                            
                            if (suggestions.size() >= 3) {
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    continue;
                }
            }
            
            if (suggestions.size() >= 3) {
                break;
            }
        }
        
        if (suggestions.isEmpty()) {
            for (int i = 1; i <= 3; i++) {
                LocalDateTime suggestedDateTime = LocalDateTime.now()
                    .plusDays(i)
                    .withHour(10)
                    .withMinute(0);
                
                Map<String, String> suggestion = new HashMap<>();
                suggestion.put("day", getArabicDayName(suggestedDateTime.getDayOfWeek().getValue()));
                suggestion.put("date", suggestedDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                suggestion.put("time", "10:00");
                suggestion.put("fullDateTime", suggestedDateTime.format(DateTimeFormatter.ISO_DATE_TIME));
                suggestion.put("reason", "وقت افتراضي متاح");
                suggestion.put("confidence", "متوسطة");
                suggestion.put("duration", duration + " دقيقة");
                
                suggestions.add(suggestion);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("serviceType", serviceType);
        result.put("duration", duration + " دقيقة");
        result.put("workingHours", startHour + " - " + endHour);
        result.put("suggestions", suggestions);
        result.put("totalSuggestions", suggestions.size());
        result.put("message", "🤖 تم اقتراح الأوقات المتاحة (وضع عدم الاتصال)");
        result.put("mode", "offline");
        result.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        
        return result;
    }
    
    public Map<String, Object> getLegalAdvice(String question, String context) {
        
        System.out.println("🤖 Legal Advice Service: Working in OFFLINE mode");
        
        Map<String, String> generalAdvice = new HashMap<>();
        generalAdvice.put("عقود", "1. اقرأ العقد كاملاً قبل التوقيع\n2. تأكد من جميع البنود\n3. استشر محامياً إذا كان هناك غموض\n4. احتفظ بنسخة موقعة من العقد\n5. تأكد من تاريخ البدء والانتهاء");
        generalAdvice.put("قضايا", "1. جمع جميع الأدلة والوثائق\n2. توثيق جميع المراسلات\n3. الالتزام بالمواعيد القانونية\n4. استعن بمحامي متخصص\n5. احفظ حقوقك في التقاضي");
        generalAdvice.put("استشارات", "1. حدد المشكلة بوضوح\n2. أحضر جميع المستندات\n3. اختر الوقت المناسب للمناقشة\n4. استمع لنصائح المحامي\n5. اتبع الخطة المتفق عليها");
        generalAdvice.put("عامة", "1. استشر محامياً متخصصاً في مجال مشكلتك\n2. احفظ جميع المستندات والمراسلات\n3. التزم بالمواعيد القانونية\n4. لا توقع على مستندات غير مفهومة\n5. تعرف على حقوقك وواجباتك");
        
        String adviceType = "عامة";
        String specificAdvice = generalAdvice.get("عامة");
        
        if (question.contains("عقد") || question.contains("اتفاق") || question.contains("عقود")) {
            adviceType = "عقود";
            specificAdvice = generalAdvice.get("عقود");
        } else if (question.contains("قضية") || question.contains("دعوى") || question.contains("محكمة")) {
            adviceType = "قضايا";
            specificAdvice = generalAdvice.get("قضايا");
        } else if (question.contains("استشارة") || question.contains("نصيحة") || question.contains("مشورة")) {
            adviceType = "استشارات";
            specificAdvice = generalAdvice.get("استشارات");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("question", question);
        result.put("context", context != null ? context : "لا يوجد سياق محدد");
        result.put("adviceType", adviceType);
        result.put("advice", specificAdvice);
        result.put("recommendations", Arrays.asList(
            "استشارة محامٍ متخصص",
            "جمع جميع الوثائق ذات الصلة",
            "التواصل مع الجهات المختصة إذا لزم الأمر",
            "الالتزام بالمواعيد القانونية",
            "توثيق جميع الخطوات"
        ));
        result.put("warning", "⚠️ هذه نصائح عامة ولا تغني عن استشارة قانونية متخصصة");
        result.put("mode", "offline");
        result.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        
        return result;
    }
    
    public List<Map<String, String>> suggestMultipleTimes(String date, int duration, List<String> busyTimes) {
        List<Map<String, String>> times = new ArrayList<>();
        
        String[] timeSlots = {"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00"};
        
        for (String timeSlot : timeSlots) {
            if (!isTimeSlotBusy(date, timeSlot, busyTimes)) {
                Map<String, String> slot = new HashMap<>();
                slot.put("time", timeSlot);
                slot.put("status", "متاح ✅");
                slot.put("duration", duration + " دقيقة");
                slot.put("recommendation", "وقت مناسب");
                times.add(slot);
            } else {
                Map<String, String> slot = new HashMap<>();
                slot.put("time", timeSlot);
                slot.put("status", "مشغول ❌");
                slot.put("duration", duration + " دقيقة");
                slot.put("recommendation", "جرب وقتاً آخر");
                times.add(slot);
            }
        }
        
        return times;
    }
    
    
    
    private boolean isWithinWorkingHours(LocalTime time, String startHour, String endHour) {
        try {
            LocalTime start = LocalTime.parse(startHour);
            LocalTime end = LocalTime.parse(endHour);
            return !time.isBefore(start) && time.isBefore(end);
        } catch (Exception e) {
            return !time.isBefore(LocalTime.of(8, 0)) && time.isBefore(LocalTime.of(17, 0));
        }
    }
    
    private boolean isTimeBusy(LocalDateTime dateTime, List<String> busyTimes) {
        if (busyTimes == null || busyTimes.isEmpty()) {
            return false;
        }
        
        String targetTime = dateTime.format(DateTimeFormatter.ISO_DATE_TIME);
        for (String busyTime : busyTimes) {
            if (busyTime.contains(targetTime.substring(0, 16))) { // Compare date and time (without seconds)
                return true;
            }
        }
        return false;
    }
    
    private boolean isTimeSlotBusy(String date, String timeSlot, List<String> busyTimes) {
        if (busyTimes == null || busyTimes.isEmpty()) {
            return false;
        }
        
        String targetTime = date + "T" + timeSlot;
        return busyTimes.stream().anyMatch(busyTime -> busyTime.contains(targetTime));
    }
    
    private String getArabicDayName(int dayOfWeek) {
        return switch (dayOfWeek) {
            case 1 -> "الأحد";
            case 2 -> "الإثنين";
            case 3 -> "الثلاثاء";
            case 4 -> "الأربعاء";
            case 5 -> "الخميس";
            case 6 -> "الجمعة";
            case 7 -> "السبت";
            default -> "غير محدد";
        };
    }
}