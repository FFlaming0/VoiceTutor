package tech.fflamingo.historyserver.body;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 * @description 删除历史记录中使用的body
 * @author FFlamingO
 * @date 2025-03-08 16:45:12
 * @version 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeleteBody {
    private List<Integer> ids;
    private Boolean all;
}