import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import axiosClient from '@api/axiosClient';
import type { Demand, DemandRequest } from '../../types/demand.types';
import type { PagedResponse } from '../../types/pagination.types';

export const useDemands = (page: number, size: number) =>
  useQuery({
    queryKey: ['demands', page, size],
    queryFn: async (): Promise<PagedResponse<Demand>> => {
      const response = await axiosClient.get<PagedResponse<Demand>>('/api/demands', { params: { page, size } });
      return response.data;
    }
  });

export const useCreateDemand = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (request: DemandRequest): Promise<Demand> => {
      const response = await axiosClient.post<Demand>('/api/demands', request);
      return response.data;
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['demands'] });
    }
  });
};
